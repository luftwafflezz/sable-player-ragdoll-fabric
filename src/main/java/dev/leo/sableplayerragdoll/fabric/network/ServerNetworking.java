package dev.leo.sableplayerragdoll.fabric.network;

import java.util.Collection;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Sends payloads only to clients that have the mod. */
public final class ServerNetworking {
   private ServerNetworking() {
   }

   public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
      if (ServerPlayNetworking.canSend(player, payload.type())) {
         ServerPlayNetworking.send(player, payload);
      }
   }

   public static void sendToTracking(Entity entity, CustomPacketPayload payload) {
      sendAll(PlayerLookup.tracking(entity), payload);
   }

   public static void sendToAll(ServerPlayer anyPlayer, CustomPacketPayload payload) {
      sendAll(PlayerLookup.all(anyPlayer.server), payload);
   }

   private static void sendAll(Collection<ServerPlayer> players, CustomPacketPayload payload) {
      for (ServerPlayer player : players) {
         sendToPlayer(player, payload);
      }
   }
}
