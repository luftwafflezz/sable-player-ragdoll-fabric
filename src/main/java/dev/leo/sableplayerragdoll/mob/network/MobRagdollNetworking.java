package dev.leo.sableplayerragdoll.mob.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import dev.leo.sableplayerragdoll.SablePlayerRagdoll;

public final class MobRagdollNetworking {
    private MobRagdollNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(MobRagdollSpawnPacket.TYPE, MobRagdollSpawnPacket.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(MobRagdollDespawnPacket.TYPE, MobRagdollDespawnPacket.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(MobRagdollLaunchRequestPacket.TYPE, MobRagdollLaunchRequestPacket.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(MobRagdollSourceStatePacket.TYPE, MobRagdollSourceStatePacket.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(MobRagdollSpawnPacket.TYPE, (packet, context) -> MobRagdollSpawnPacket.handle(packet, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(MobRagdollDespawnPacket.TYPE, (packet, context) -> MobRagdollDespawnPacket.handle(packet, context.player()));
    }
}
