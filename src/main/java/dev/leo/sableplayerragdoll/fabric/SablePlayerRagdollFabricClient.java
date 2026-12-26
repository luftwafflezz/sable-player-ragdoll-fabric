package dev.leo.sableplayerragdoll.fabric;

import dev.leo.sableplayerragdoll.block.RagdollPartBlock;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import dev.leo.sableplayerragdoll.fabric.client.ClientNetworking;
import dev.leo.sableplayerragdoll.fabric.client.RagdollCameraHelper;
import dev.leo.sableplayerragdoll.fabric.client.RagdollControlsHint;
import dev.leo.sableplayerragdoll.fabric.client.RagdollControlsHud;
import dev.leo.sableplayerragdoll.fabric.client.RagdollDollEntityRenderer;
import dev.leo.sableplayerragdoll.fabric.client.RagdollGrabClient;
import dev.leo.sableplayerragdoll.fabric.client.RagdollInputClient;
import dev.leo.sableplayerragdoll.fabric.client.RagdollKeybinds;
import dev.leo.sableplayerragdoll.fabric.client.RagdollPartBlockEntityRenderer;
import dev.leo.sableplayerragdoll.fabric.client.RagdollSeatEntityRenderer;
import dev.leo.sableplayerragdoll.fabric.config.RagdollClientConfig;
import dev.leo.sableplayerragdoll.mob.MobRagdollBlocks;
import dev.leo.sableplayerragdoll.mob.block.MobRagdollPartBlock;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollPartBlockEntityRenderer;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public final class SablePlayerRagdollFabricClient implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      ConfigScreenFactoryRegistry.INSTANCE.register("sable_player_ragdoll", ConfigurationScreen::new);
      RagdollClientConfig.register();
      ClientNetworking.init();
      RagdollCameraHelper.init();
      RagdollKeybinds.init();
      RagdollInputClient.init();
      RagdollControlsHint.init();
      RagdollGrabClient.init();

      EntityRendererRegistry.register(RagdollBlockRegistration.RAGDOLL_SEAT_ENTITY, RagdollSeatEntityRenderer::new);
      EntityRendererRegistry.register(RagdollBlockRegistration.RAGDOLL_DOLL_ENTITY, RagdollDollEntityRenderer::new);
      BlockEntityRenderers.register(RagdollBlockRegistration.RAGDOLL_PART_BLOCK_ENTITY, RagdollPartBlockEntityRenderer::new);
      BlockEntityRenderers.register(MobRagdollBlocks.MOB_RAGDOLL_PART_ENTITY, MobRagdollPartBlockEntityRenderer::new);

      HudRenderCallback.EVENT.register(RagdollControlsHud::render);
      WorldRenderEvents.BLOCK_OUTLINE.register((context, outline) ->
         !(outline.blockState().getBlock() instanceof RagdollPartBlock || outline.blockState().getBlock() instanceof MobRagdollPartBlock));
      // SUCCESS skips breaking on the client but still tells the server, which passes the hit to the ragdolled entity.
      AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
         level.isClientSide() && blocksItemUse(level, pos) ? InteractionResult.SUCCESS : InteractionResult.PASS);
   }

   /** True when the target is a ragdoll, or the local player is one. */
   public static boolean blocksItemUse(Level level, BlockPos pos) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity instanceof RagdollPartBlockEntity || blockEntity instanceof MobRagdollPartBlockEntity) return true;
      var player = Minecraft.getInstance().player;
      return player != null && player.getVehicle() instanceof RagdollSeatEntity;
   }
}
