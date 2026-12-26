package dev.leo.sableplayerragdoll.neoforge;

import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollPlayerRenderers;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollPartRenderState;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollPartRenderState;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.core.registries.ClientRegistries;
import dev.leo.sableplayerragdoll.block.RagdollPartBlock;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.entity.RagdollDollEntity;
import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollCameraHelper;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollDollEntityRenderer;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollControlsHint;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollControlsHud;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollInputClient;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollKeybinds;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollPartBlockEntityRenderer;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollSeatEntityRenderer;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollGrabClient;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollBlockInteractClient;
import dev.leo.sableplayerragdoll.neoforge.config.RagdollClientConfig;
import dev.leo.sableplayerragdoll.mob.MobRagdollBlocks;
import dev.leo.sableplayerragdoll.mob.block.MobRagdollPartBlock;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollPartBlockEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "sable_player_ragdoll", dist = {Dist.CLIENT})
public final class SablePlayerRagdollNeoForgeClient {
   @SuppressWarnings("unchecked")
   public SablePlayerRagdollNeoForgeClient(ModContainer container, IEventBus modBus) {
      container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) ConfigurationScreen::new);
      RagdollClientConfig.register(container);
      RagdollCameraHelper.init();
      RagdollKeybinds.init(modBus);
      RagdollInputClient.init();
      RagdollControlsHint.init();
      RagdollGrabClient.init();
      RagdollBlockInteractClient.init();
      registerRenderers(modBus);
      modBus.addListener(RagdollPlayerRenderers::onAddLayers);
      modBus.addListener(SablePlayerRagdollNeoForgeClient::registerGuiLayers);
      NeoForge.EVENT_BUS.addListener(SablePlayerRagdollNeoForgeClient::onRenderHighlight);
   }

   private static void onRenderHighlight(ExtractBlockOutlineRenderStateEvent event) {
      Level level = Minecraft.getInstance().level;
      if (level == null) {
         return;
      }
      var block = level.getBlockState(event.getBlockPos()).getBlock();
      if (block instanceof RagdollPartBlock || block instanceof MobRagdollPartBlock) {
         event.setCanceled(true);
      }
   }

   private static void registerGuiLayers(RegisterHudLayersEvent event) {
      event.registerAboveAll(
         Identifier.fromNamespaceAndPath("sable_player_ragdoll", "ragdoll_controls"),
         RagdollControlsHud::render
      );
   }

   private static void registerRenderers(IEventBus modBus) {
      DeferredRegister<EntityRendererProvider<?>> entities = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, "sable_player_ragdoll");
      entities.register("ragdoll_seat", () -> (EntityRendererProvider<RagdollSeatEntity>) RagdollSeatEntityRenderer::new);
      entities.register("ragdoll_doll", () -> (EntityRendererProvider<RagdollDollEntity>) RagdollDollEntityRenderer::new);
      entities.register(modBus);

      DeferredRegister<BlockEntityRendererProvider<?, ?>> blockEntities = DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, "sable_player_ragdoll");
      blockEntities.register("ragdoll_part",
         () -> (BlockEntityRendererProvider<RagdollPartBlockEntity, RagdollPartRenderState>) RagdollPartBlockEntityRenderer::new);
      blockEntities.register("mob_ragdoll_part",
         () -> (BlockEntityRendererProvider<MobRagdollPartBlockEntity, MobRagdollPartRenderState>) MobRagdollPartBlockEntityRenderer::new);
      blockEntities.register(modBus);
   }
}
