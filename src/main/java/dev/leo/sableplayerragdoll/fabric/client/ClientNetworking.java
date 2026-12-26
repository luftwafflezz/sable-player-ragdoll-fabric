package dev.leo.sableplayerragdoll.fabric.client;

import dev.leo.sableplayerragdoll.fabric.network.RagdollGrabSyncPacket;
import dev.leo.sableplayerragdoll.fabric.network.RagdollPoseResponsePacket;
import dev.leo.sableplayerragdoll.fabric.network.RagdollRequestPosePacket;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollClientExtractor;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollClientState;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollLaunchRequestPacket;
import dev.leo.sableplayerragdoll.mob.network.MobRagdollSourceStatePacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;

public final class ClientNetworking {
   private ClientNetworking() {
   }

   public static void init() {
      ClientPlayNetworking.registerGlobalReceiver(RagdollGrabSyncPacket.TYPE, (packet, context) -> handleGrabSync(packet));
      ClientPlayNetworking.registerGlobalReceiver(RagdollRequestPosePacket.TYPE, (packet, context) -> handleRequestPose(packet));
      ClientPlayNetworking.registerGlobalReceiver(MobRagdollLaunchRequestPacket.TYPE,
         (packet, context) -> MobRagdollClientExtractor.extractAndSend(packet.entityId(), packet.suppressDeathEffects()));
      ClientPlayNetworking.registerGlobalReceiver(MobRagdollSourceStatePacket.TYPE, (packet, context) -> handleSourceState(packet));
   }

   /** Does nothing when the server does not have the mod. */
   public static void sendToServer(CustomPacketPayload payload) {
      if (Minecraft.getInstance().getConnection() != null && ClientPlayNetworking.canSend(payload.type())) {
         ClientPlayNetworking.send(payload);
      }
   }

   private static void handleGrabSync(RagdollGrabSyncPacket packet) {
      if (packet.grabbing()) {
         RagdollGrabState.add(packet.playerId());
         return;
      }
      RagdollGrabState.remove(packet.playerId());
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getUUID().equals(packet.playerId())) {
         RagdollGrabClient.clearActive();
      }
   }

   private static void handleRequestPose(RagdollRequestPosePacket packet) {
      if (Minecraft.getInstance().player == null) return;
      sendToServer(new RagdollPoseResponsePacket(
         packet.requestId(),
         RagdollClientPoseCapture.capture(),
         Minecraft.getInstance().player.yBodyRot
      ));
   }

   private static void handleSourceState(MobRagdollSourceStatePacket packet) {
      if (Minecraft.getInstance().level == null) return;
      Entity entity = Minecraft.getInstance().level.getEntity(packet.entityId());
      if (entity != null) {
         MobRagdollClientState.setHidden(entity, packet.hidden());
      }
   }
}
