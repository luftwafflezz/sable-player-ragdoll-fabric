package dev.leo.sableplayerragdoll.neoforge.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import dev.leo.sableplayerragdoll.neoforge.network.RagdollTriggerPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class RagdollKeybinds {
   private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
      Identifier.fromNamespaceAndPath("sable_player_ragdoll", "controls"));
   private static final KeyMapping RAGDOLL_KEY = new KeyMapping(
      "key.sable_player_ragdoll.ragdoll",
      InputConstants.Type.KEYBOARD,
      InputConstants.KEY_H,
      CATEGORY
   );

   private RagdollKeybinds() {
   }

   public static void init(IEventBus modBus) {
      modBus.addListener(RagdollKeybinds::registerKeyMappings);
      NeoForge.EVENT_BUS.addListener(RagdollKeybinds::onClientTick);
   }

   private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
      event.registerCategory(CATEGORY);
      event.register(RAGDOLL_KEY);
   }

   private static void onClientTick(Post event) {
      while (RAGDOLL_KEY.consumeClick()) {
         if (Minecraft.getInstance().player != null) {
            ClientPacketDistributor.sendToServer(
               new RagdollTriggerPacket(RagdollClientPoseCapture.capture(), Minecraft.getInstance().player.yBodyRot),
               new CustomPacketPayload[0]
            );
         }
      }
   }
}
