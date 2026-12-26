package dev.leo.sableplayerragdoll.fabric.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.mojang.blaze3d.platform.InputConstants;
import dev.leo.sableplayerragdoll.fabric.network.RagdollTriggerPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class RagdollKeybinds {
   private static final KeyMapping RAGDOLL_KEY = new KeyMapping(
      "key.sable_player_ragdoll.ragdoll",
      InputConstants.Type.KEYSYM,
      GLFW.GLFW_KEY_H,
      "key.categories.sable_player_ragdoll"
   );

   private RagdollKeybinds() {
   }

   public static void init() {
      KeyBindingHelper.registerKeyBinding(RAGDOLL_KEY);
      ClientTickEvents.END_CLIENT_TICK.register(RagdollKeybinds::onClientTick);
   }

   private static void onClientTick(Minecraft minecraft) {
      while (RAGDOLL_KEY.consumeClick()) {
         if (Minecraft.getInstance().player != null) {
            ClientNetworking.sendToServer(
               new RagdollTriggerPacket(RagdollClientPoseCapture.capture(), Minecraft.getInstance().player.yBodyRot)
            );
         }
      }
   }
}
