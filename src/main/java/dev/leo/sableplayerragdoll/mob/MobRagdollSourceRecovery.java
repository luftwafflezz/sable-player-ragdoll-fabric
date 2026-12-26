package dev.leo.sableplayerragdoll.mob;

import net.minecraft.core.UUIDUtil;
import dev.leo.sableplayerragdoll.physics.RagdollBlockLifetime;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class MobRagdollSourceRecovery {
    private static final String KEY = "sable_player_ragdoll_mob_recovery";

    private MobRagdollSourceRecovery() {}

    public static void begin(LivingEntity entity, UUID session, long expiresAt) {
        // Never snapshot flags that this mod has already overridden.
        restore(entity);
        CompoundTag tag = new CompoundTag();
        tag.store("Session", UUIDUtil.CODEC, session);
        tag.putLong("ExpiresAt", expiresAt);
        tag.putLong("CreatedAt", entity.level().getGameTime());
        tag.putBoolean("Invisible", entity.isInvisible());
        tag.putBoolean("NoPhysics", entity.noPhysics);
        if (entity instanceof Mob mob) tag.putBoolean("NoAI", mob.isNoAi());
        entity.getPersistentData().put(KEY, tag);
        entity.getPersistentData().store(RagdollBlockLifetime.SOURCE_SESSION, UUIDUtil.CODEC, session);
    }

    public static boolean hasRecord(LivingEntity entity) {
        return entity.getPersistentData().getCompoundOrEmpty(KEY).read("Session", UUIDUtil.CODEC).isPresent();
    }

    public static UUID session(LivingEntity entity) {
        var tag = entity.getPersistentData().getCompoundOrEmpty(KEY);
        return tag.read("Session", UUIDUtil.CODEC).isPresent() ? tag.read("Session", UUIDUtil.CODEC).orElseThrow() : null;
    }

    public static boolean active(LivingEntity entity) {
        return active(entity.getPersistentData(), entity.level().getGameTime());
    }

    static boolean active(CompoundTag data, long now) {
        var tag = data.getCompoundOrEmpty(KEY);
        return tag.read("Session", UUIDUtil.CODEC).isPresent() && data.read(RagdollBlockLifetime.SOURCE_SESSION, UUIDUtil.CODEC).isPresent()
                && tag.read("Session", UUIDUtil.CODEC).orElseThrow().equals(data.read(RagdollBlockLifetime.SOURCE_SESSION, UUIDUtil.CODEC).orElseThrow())
                && now < tag.getLongOr("ExpiresAt", 0L);
    }

    public static boolean matches(LivingEntity entity, UUID session) {
        var data = entity.getPersistentData();
        return session != null && data.read(RagdollBlockLifetime.SOURCE_SESSION, UUIDUtil.CODEC).isPresent()
                && session.equals(data.read(RagdollBlockLifetime.SOURCE_SESSION, UUIDUtil.CODEC).orElseThrow());
    }

    public static void extend(LivingEntity entity, long expiresAt) {
        CompoundTag tag = entity.getPersistentData().getCompoundOrEmpty(KEY);
        if (!tag.read("Session", UUIDUtil.CODEC).isPresent()) return;
        tag.putLong("ExpiresAt", expiresAt);
        entity.getPersistentData().put(KEY, tag);
    }

    public static void restore(LivingEntity entity) {
        var data = entity.getPersistentData();
        CompoundTag tag = data.getCompoundOrEmpty(KEY);
        if (!tag.read("Session", UUIDUtil.CODEC).isPresent()) return;
        if (matches(entity, tag.read("Session", UUIDUtil.CODEC).orElseThrow())) {
            data.remove(RagdollBlockLifetime.SOURCE_SESSION);
            entity.setInvisible(tag.getBooleanOr("Invisible", false));
            entity.noPhysics = tag.getBooleanOr("NoPhysics", false);
            if (entity instanceof Mob mob) mob.setNoAi(tag.getBooleanOr("NoAI", false));
        }
        data.remove(KEY);
        entity.refreshDimensions();
    }

    public static void clear(LivingEntity entity) {
        entity.getPersistentData().remove(RagdollBlockLifetime.SOURCE_SESSION);
        entity.getPersistentData().remove(KEY);
    }
}
