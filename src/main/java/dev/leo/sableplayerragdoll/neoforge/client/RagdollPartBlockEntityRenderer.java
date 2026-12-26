package dev.leo.sableplayerragdoll.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.leo.sableplayerragdoll.SablePlayerRagdoll;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import dev.leo.sableplayerragdoll.client.render.MaskedSubmitNodeCollector;
import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.Deadmau5EarsLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;

public final class RagdollPartBlockEntityRenderer implements BlockEntityRenderer<RagdollPartBlockEntity, RagdollPartRenderState> {
   private static final boolean CURIOS_LOADED = ModList.get().isLoaded("curios");
   private static final Set<Class<?>> FAILED_LAYERS = new HashSet<>();

   /** Wears the items of whichever part is being drawn. It is never added to the level. */
   @Nullable
   private RemotePlayer mannequin;

   public RagdollPartBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
   }

   @Override
   public RagdollPartRenderState createRenderState() {
      return new RagdollPartRenderState();
   }

   @Override
   public void extractRenderState(
      RagdollPartBlockEntity blockEntity, RagdollPartRenderState state, float partialTicks, Vec3 cameraPosition,
      ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
   ) {
      BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
      BodyPart bodyPart = blockEntity.bodyPart();
      state.bodyPart = bodyPart;
      state.hidden = bodyPart == BodyPart.HEAD && isLocalFirstPersonRagdoll(blockEntity);
      state.player = null;
      state.curiosSource = null;
      ClientLevel level = Minecraft.getInstance().level;
      if (state.hidden || level == null) {
         return;
      }

      PlayerSkin skin = RagdollPlayerRenderers.skin(blockEntity.skinProfile());
      state.renderer = RagdollPlayerRenderers.get(skin.model());
      if (state.renderer == null) {
         return;
      }

      if (this.mannequin == null || this.mannequin.level() != level) {
         this.mannequin = new RemotePlayer(level, blockEntity.skinProfile());
         // Render states ask for an ID, which only entities in a level get
         this.mannequin.setId(-1);
      }
      for (EquipmentSlot slot : drawnSlots()) {
         boolean onThisPart = slotsForPart(bodyPart).contains(slot);
         this.mannequin.setItemSlot(slot, onThisPart ? blockEntity.itemBySlot(slot) : ItemStack.EMPTY);
      }

      AvatarRenderState player = state.renderer.createRenderState(this.mannequin, partialTicks);
      player.skin = skin;
      player.lightCoords = state.lightCoords;
      player.showHat = player.showJacket = player.showCape = true;
      player.showLeftSleeve = player.showRightSleeve = player.showLeftPants = player.showRightPants = true;
      player.capeFlap = player.capeLean = player.capeLean2 = 0.0F;
      player.isInvisible = player.isInvisibleToPlayer = false;
      player.nameTag = null;

      AbstractClientPlayer wearer = this.mannequin;
      if (!blockEntity.isCorpse() && level.getPlayerByUUID(blockEntity.skinProfile().id()) instanceof AbstractClientPlayer owner) {
         wearer = owner;
         player.id = owner.getId();
         player.hasRedOverlay = owner.hurtTime > 0;
         player.showCape = owner.isModelPartShown(PlayerModelPart.CAPE);
      }
      state.player = player;
      if (CURIOS_LOADED && blockEntity.hasCurioItems()) {
         state.curiosSource = blockEntity;
         state.curiosWearer = wearer;
      }
   }

   private static boolean isLocalFirstPersonRagdoll(RagdollPartBlockEntity blockEntity) {
      Minecraft minecraft = Minecraft.getInstance();
      Player player = minecraft.player;
      return player != null
         && minecraft.options.getCameraType() == CameraType.FIRST_PERSON
         && player.getVehicle() instanceof RagdollSeatEntity
         && player.getUUID().equals(blockEntity.skinProfile().id());
   }

   @Override
   public void submit(RagdollPartRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
      if (state.hidden || state.renderer == null || state.player == null) {
         return;
      }

      PlayerModel model = state.renderer.getModel();
      poseStack.pushPose();
      positionPart(model, state.bodyPart, poseStack);

      new MaskedSubmitNodeCollector(collector, new RagdollPlayerRenderers.PlayerLimbMask(state.bodyPart, false), false).submitModel(
         model, state.player, poseStack, RenderTypes.entityTranslucent(state.player.skin.body().texturePath()),
         state.lightCoords, LivingEntityRenderer.getOverlayCoords(state.player, 0.0F), 0);

      // Layers place held items with the pose that the model has right now
      model.setupAnim(state.player);
      model.resetPose();
      for (RenderLayer<AvatarRenderState, PlayerModel> layer : state.renderer.layers) {
         this.submitLayer(layer, state, poseStack, collector);
      }

      if (state.curiosSource != null && state.curiosWearer != null) {
         CuriosRenderHelper.submit(state, poseStack,
            new MaskedSubmitNodeCollector(collector, new RagdollPlayerRenderers.PlayerLimbMask(state.bodyPart, true), true));
      }
      poseStack.popPose();
   }

   private void submitLayer(RenderLayer<AvatarRenderState, PlayerModel> layer, RagdollPartRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
      String layerClass = layer.getClass().getName();
      // Curios are drawn from the items stored in the block
      if (layerClass.equals("top.theillusivec4.curios.client.CuriosLayer") || FAILED_LAYERS.contains(layer.getClass())) {
         return;
      }
      // YDM Weapon Master
      if (state.bodyPart != BodyPart.TORSO
            && (layerClass.equals("com.minecraftserverzone.weaponmaster.itemlayers.HumanoidItemLayer")
               || layerClass.equals("com.minecraftserverzone.weaponmaster.itemlayers.HumanoidItemLayerLac"))) {
         return;
      }

      boolean headLayer = layer instanceof CustomHeadLayer || layer instanceof Deadmau5EarsLayer;
      if (headLayer && state.bodyPart != BodyPart.HEAD) {
         return;
      }
      var mask = new RagdollPlayerRenderers.PlayerLimbMask(state.bodyPart, headLayer || state.bodyPart == BodyPart.TORSO);
      poseStack.pushPose();
      try {
         layer.submit(poseStack, new MaskedSubmitNodeCollector(collector, mask, true), state.lightCoords, state.player, 0.0F, 0.0F);
      } catch (RuntimeException error) {
         FAILED_LAYERS.add(layer.getClass());
         SablePlayerRagdoll.LOGGER.warn("[sable_player_ragdoll] {} can't draw on ragdolls, skipping it", layerClass, error);
      } finally {
         poseStack.popPose();
      }
   }

   private static void positionPart(PlayerModel model, BodyPart bodyPart, PoseStack poseStack) {
      poseStack.translate(0.5F, 0.5F, 0.5F);
      poseStack.rotateDegrees(Axis.YP, 180.0F);
      float partScale = bodyPart.renderScale();
      poseStack.scale(-partScale, -partScale, partScale);
      PartPose pivot = RagdollPlayerRenderers.part(model, bodyPart).getInitialPose();
      poseStack.translate(-pivot.x() / 16.0F, -pivot.y() / 16.0F, -pivot.z() / 16.0F);
      // Per-part corrections, in pixels (1/16 block) like the pivot above.
      switch (bodyPart) {
         case HEAD -> nudge(poseStack, 0.0F, 4.0F, 0.0F);
         case TORSO -> nudge(poseStack, 0.0F, -6.5F, 0.0F);
         case LEFT_ARM -> nudge(poseStack, -2.0F, -4.0F, 0.0F);
         case RIGHT_ARM -> nudge(poseStack, 0.0F, -4.0F, 0.0F);
         case LEFT_LEG, RIGHT_LEG -> nudge(poseStack, -1.0F, -6.0F, 0.0F);
      }
   }

   private static void nudge(PoseStack poseStack, float xPixels, float yPixels, float zPixels) {
      poseStack.translate(xPixels / 16.0F, yPixels / 16.0F, zPixels / 16.0F);
   }

   private static Set<EquipmentSlot> drawnSlots() {
      return EnumSet.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
   }

   private static Set<EquipmentSlot> slotsForPart(BodyPart bodyPart) {
      return switch (bodyPart) {
         case HEAD -> EnumSet.of(EquipmentSlot.HEAD);
         case TORSO -> EnumSet.of(EquipmentSlot.CHEST, EquipmentSlot.LEGS);
         case RIGHT_ARM -> EnumSet.of(EquipmentSlot.MAINHAND, EquipmentSlot.CHEST);
         case LEFT_ARM -> EnumSet.of(EquipmentSlot.OFFHAND, EquipmentSlot.CHEST);
         case LEFT_LEG, RIGHT_LEG -> EnumSet.of(EquipmentSlot.LEGS, EquipmentSlot.FEET);
      };
   }
}
