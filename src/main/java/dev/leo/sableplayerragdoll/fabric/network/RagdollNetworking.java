package dev.leo.sableplayerragdoll.fabric.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class RagdollNetworking {
   private static final ResourceLocation GRAB_SLOWDOWN_ID = ResourceLocation.fromNamespaceAndPath("sable_player_ragdoll", "grab_slowdown");

   private RagdollNetworking() {
   }

   public static void register() {
      PayloadTypeRegistry.playS2C().register(RagdollGrabSyncPacket.TYPE, RagdollGrabSyncPacket.STREAM_CODEC);
      PayloadTypeRegistry.playS2C().register(RagdollRequestPosePacket.TYPE, RagdollRequestPosePacket.STREAM_CODEC);
      PayloadTypeRegistry.playC2S().register(RagdollTriggerPacket.TYPE, RagdollTriggerPacket.STREAM_CODEC);
      PayloadTypeRegistry.playC2S().register(RagdollGrabPacket.TYPE, RagdollGrabPacket.STREAM_CODEC);
      PayloadTypeRegistry.playC2S().register(RagdollInputPacket.TYPE, RagdollInputPacket.STREAM_CODEC);
      PayloadTypeRegistry.playC2S().register(RagdollArmInputPacket.TYPE, RagdollArmInputPacket.STREAM_CODEC);
      PayloadTypeRegistry.playC2S().register(RagdollPoseResponsePacket.TYPE, RagdollPoseResponsePacket.STREAM_CODEC);

      ServerPlayNetworking.registerGlobalReceiver(RagdollTriggerPacket.TYPE, (packet, context) -> RagdollTriggerPacket.handle(packet, context.player()));
      ServerPlayNetworking.registerGlobalReceiver(RagdollGrabPacket.TYPE, (packet, context) -> RagdollGrabPacket.handle(packet, context.player()));
      ServerPlayNetworking.registerGlobalReceiver(RagdollInputPacket.TYPE, (packet, context) -> RagdollInputPacket.handle(packet, context.player()));
      ServerPlayNetworking.registerGlobalReceiver(RagdollArmInputPacket.TYPE, (packet, context) -> RagdollArmInputPacket.handle(packet, context.player()));
      ServerPlayNetworking.registerGlobalReceiver(RagdollPoseResponsePacket.TYPE, (packet, context) -> RagdollPoseResponsePacket.handle(packet, context.player()));
   }

   public static void notifyReleased(ServerPlayer player) {
      player.connection.send(new ClientboundSetEntityMotionPacket(player.getId(), player.getDeltaMovement()));
   }

   public static void notifyRequestPose(ServerPlayer player, long requestId) {
      ServerNetworking.sendToPlayer(player, new RagdollRequestPosePacket(requestId));
   }

   public static void notifyGrabStarted(ServerPlayer player) {
      applySlowdown(player);
      ServerNetworking.sendToAll(player, new RagdollGrabSyncPacket(player.getUUID(), true));
   }

   public static void notifyGrabEnded(ServerPlayer player) {
      removeSlowdown(player);
      ServerNetworking.sendToAll(player, new RagdollGrabSyncPacket(player.getUUID(), false));
   }

   private static void applySlowdown(ServerPlayer player) {
      AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
      if (attr == null) return;
      attr.removeModifier(GRAB_SLOWDOWN_ID);
      attr.addTransientModifier(new AttributeModifier(GRAB_SLOWDOWN_ID, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
   }

   private static void removeSlowdown(ServerPlayer player) {
      AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
      if (attr != null) attr.removeModifier(GRAB_SLOWDOWN_ID);
   }
}
