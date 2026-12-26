package dev.leo.sableplayerragdoll.mob.network;

import dev.leo.sableplayerragdoll.SablePlayerRagdoll;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record MobRagdollLaunchRequestPacket(int entityId, boolean suppressDeathEffects) implements CustomPacketPayload {
    public static final Type<MobRagdollLaunchRequestPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SablePlayerRagdoll.MOD_ID, "mob_ragdoll_launch_request")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, MobRagdollLaunchRequestPacket> STREAM_CODEC = StreamCodec.of(
            MobRagdollLaunchRequestPacket::encode,
            MobRagdollLaunchRequestPacket::decode
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void encode(RegistryFriendlyByteBuf buffer, MobRagdollLaunchRequestPacket packet) {
        buffer.writeVarInt(packet.entityId());
        buffer.writeBoolean(packet.suppressDeathEffects());
    }

    private static MobRagdollLaunchRequestPacket decode(RegistryFriendlyByteBuf buffer) {
        return new MobRagdollLaunchRequestPacket(buffer.readVarInt(), buffer.readBoolean());
    }
}
