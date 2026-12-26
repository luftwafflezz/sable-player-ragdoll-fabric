package dev.leo.sableplayerragdoll.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import dev.leo.sableplayerragdoll.client.render.MaskedSubmitNodeCollector;
import dev.leo.sableplayerragdoll.entity.RagdollDollEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;

public final class RagdollDollEntityRenderer extends LivingEntityRenderer<RagdollDollEntity, RagdollDollEntityRenderer.State, PlayerModel> {
   private final PlayerModel defaultModel;
   private final PlayerModel slimModel;

   public RagdollDollEntityRenderer(Context context) {
      super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
      this.defaultModel = this.model;
      this.slimModel = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(RagdollDollEntity entity, State state, float partialTicks) {
      super.extractRenderState(entity, state, partialTicks);
      state.skin = RagdollPlayerRenderers.skin(entity.getSkinProfile());
      state.bodyPart = switch (entity.getBodyPart()) {
         case TORSO -> BodyPart.TORSO;
         case HEAD -> BodyPart.HEAD;
         case LEFT_ARM -> BodyPart.LEFT_ARM;
         case RIGHT_ARM -> BodyPart.RIGHT_ARM;
         case LEFT_LEG -> BodyPart.LEFT_LEG;
         case RIGHT_LEG -> BodyPart.RIGHT_LEG;
      };
   }

   @Override
   public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
      this.model = state.skin.model() == PlayerModelType.SLIM ? this.slimModel : this.defaultModel;
      var mask = new RagdollPlayerRenderers.PlayerLimbMask(state.bodyPart, false);
      super.submit(state, poseStack, new MaskedSubmitNodeCollector(collector, mask, false), camera);
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.skin.body().texturePath();
   }

   @Override
   protected void scale(State state, PoseStack poseStack) {
      poseStack.scale(0.9375F, 0.9375F, 0.9375F);
   }

   public static final class State extends AvatarRenderState {
      BodyPart bodyPart = BodyPart.TORSO;
   }
}
