package dev.leo.sableplayerragdoll.mob;

import net.minecraft.core.UUIDUtil;
import dev.leo.sableplayerragdoll.mob.block.MobPartRole;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.mob.api.MobRagdollLaunchOptions;
import dev.leo.sableplayerragdoll.physics.RagdollBlockOwnership;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class MobRagdollAssemblyData {
    private static final int DEFAULT_DURATION_TICKS = 80;
    private MobRagdollAssemblyData() {}

    public static void migrate(ServerLevel level, MobRagdollPartBlockEntity block,
                               dev.ryanhcode.sable.sublevel.ServerSubLevel body) {
        var id = block.ragdollIdentity();
        if (id.severed()) return;
        if (id.assembly().getIntOr("MobDataVersion", 0) >= 2) return;
        if (!block.renderAnchor() && id.createdAt() >= 0) {
            CompoundTag marker = new CompoundTag();
            marker.putInt("MobDataVersion", 2);
            id.assembly(marker);
            block.setChanged();
            return;
        }
        CompoundTag tag = id.assembly().copy();
        if (!tag.read("EntityId", UUIDUtil.CODEC).isPresent() && body != null) {
            for (var item : MobRagdollSavedData.legacyEntries(level)) {
                CompoundTag candidate = (CompoundTag) item;
                var parts = candidate.getListOrEmpty("Parts");
                for (int i = 0; i < parts.size(); i++) {
                    var part = parts.getCompoundOrEmpty(i);
                    if (!part.read("SubLevelId", UUIDUtil.CODEC).isPresent() || !body.getUniqueId().equals(part.read("SubLevelId", UUIDUtil.CODEC).orElseThrow())) continue;
                    tag = candidate.copy();
                    if (!id.known()) {
                        UUID owner = UUID.nameUUIDFromBytes(("legacy-mob:" + candidate.read("EntityId", UUIDUtil.CODEC).orElseThrow() + ":" + candidate.getLongOr("SpawnedAt", 0L))
                                .getBytes(java.nio.charset.StandardCharsets.UTF_8));
                        block.setRagdollIdentity(owner, body.getUniqueId(), part.getStringOr("Name", ""));
                    }
                    break;
                }
                if (tag.read("EntityId", UUIDUtil.CODEC).isPresent()) break;
            }
        }
        if (!tag.read("EntityId", UUIDUtil.CODEC).isPresent() && id.limb() != null) {
            for (var be : RagdollBlockOwnership.loadedBlocks(level)) {
                if (be instanceof MobRagdollPartBlockEntity anchor && anchor.renderAnchor()
                        && id.limb().equals(anchor.ragdollIdentity().limb())
                        && anchor.ragdollIdentity().assembly().read("EntityId", UUIDUtil.CODEC).isPresent()) {
                    tag = anchor.ragdollIdentity().assembly().copy();
                    break;
                }
            }
        }
        if (!tag.read("EntityId", UUIDUtil.CODEC).isPresent()) return;
        tag.putInt("MobDataVersion", 2);
        tag.remove("EntityData");
        tag.remove("EntityType");
        if (tag.read("EntityId", UUIDUtil.CODEC).isPresent() && id.owner() != null) {
            tag.store("SessionId", UUIDUtil.CODEC, id.owner());
            boolean mobless = tag.getBooleanOr("Mobless", false);
            int duration = tag.contains("DurationTicks") ? tag.getIntOr("DurationTicks", 0) : DEFAULT_DURATION_TICKS;
            long created = tag.getLongOr("SpawnedAt", 0L);
            boolean permanent = mobless && duration == MobRagdollAssembly.DEFAULT_MOBLESS_DURATION_TICKS;
            if (id.createdAt() < 0 || mobless) id.lifetime(created, permanent ? "PERMANENT" : mobless ? "TIMED" : "MOB",
                    mobless ? null : tag.read("EntityId", UUIDUtil.CODEC).orElseThrow(), permanent ? -1 : created + (long) duration);
        }
        if (!block.renderAnchor()) {
            tag = new CompoundTag();
            tag.putInt("MobDataVersion", 2);
        }
        id.assembly(tag);
        block.setChanged();
    }

    public static Map<UUID, Entry> loaded(ServerLevel level) {
        return loaded(RagdollBlockOwnership.loadedBlocks(level));
    }

    public static Map<UUID, Entry> loaded(java.util.Collection<net.minecraft.world.level.block.entity.BlockEntity> blocks) {
        Map<UUID, Entry> result = new HashMap<>();
        for (var be : blocks) {
            if (!(be instanceof MobRagdollPartBlockEntity mob) || !mob.renderAnchor()) continue;
            var id = mob.ragdollIdentity();
            if (id.owner() == null || id.severed()) continue;
            var tag = id.assembly();
            if (tag.read("EntityId", UUIDUtil.CODEC).isPresent()) result.computeIfAbsent(id.owner(), owner -> decode(tag, owner));
        }
        return result;
    }

    public static void write(ServerLevel level, Entry entry) {
        CompoundTag tag = encode(entry);
        for (var be : RagdollBlockOwnership.loadedBlocks(level)) {
            if (!(be instanceof MobRagdollPartBlockEntity mob)) continue;
            var id = mob.ragdollIdentity();
            if (entry.sessionId().equals(id.owner()) && !id.severed()) {
                CompoundTag stored = mob.renderAnchor() ? tag : new CompoundTag();
                stored.putInt("MobDataVersion", 2);
                id.assembly(stored);
                be.setChanged();
            }
        }
    }

    public static CompoundTag encode(Entry entry) {
        CompoundTag entryTag = new CompoundTag();
        entryTag.putInt("MobDataVersion", 2);
        entryTag.store("EntityId", UUIDUtil.CODEC, entry.sourceId());
        entryTag.store("SessionId", UUIDUtil.CODEC, entry.sessionId());
        entryTag.putLong("SpawnedAt", entry.spawnedAtTick);
        entryTag.putInt("DurationTicks", entry.durationTicks);
        entryTag.putInt("CorpseDurationTicks", entry.corpseDurationTicks);
        entryTag.putBoolean("FallApartOnDeath", entry.fallApartOnDeath);
        entryTag.putBoolean("Mobless", entry.mobless);
        CompoundTag posTag = new CompoundTag();
        Vec3 pos = entry.preRagdollPos;
        posTag.putDouble("X", pos.x);
        posTag.putDouble("Y", pos.y);
        posTag.putDouble("Z", pos.z);
        entryTag.put("PreRagdollPos", posTag);
        ListTag partsTag = new ListTag();
        for (var partEntry : entry.partInfos.entrySet()) {
            CompoundTag partTag = new CompoundTag();
            PartInfo info = partEntry.getValue();
            partTag.putString("Name", partEntry.getKey());
            partTag.putString("Role", info.role().getSerializedName());
            partTag.putFloat("PivotX", info.pivotX());
            partTag.putFloat("PivotY", info.pivotY());
            partTag.putFloat("PivotZ", info.pivotZ());
            partTag.putFloat("CenterX", info.centerX());
            partTag.putFloat("CenterY", info.centerY());
            partTag.putFloat("CenterZ", info.centerZ());
            partTag.putFloat("RotQx", info.rotQx());
            partTag.putFloat("RotQy", info.rotQy());
            partTag.putFloat("RotQz", info.rotQz());
            partTag.putFloat("RotQw", info.rotQw());
            UUID subLevelId = entry.partIds.get(partEntry.getKey());
            if (subLevelId != null) {
                partTag.store("LimbId", UUIDUtil.CODEC, subLevelId);
            }
            partsTag.add(partTag);
        }
        entryTag.put("Parts", partsTag);
        return entryTag;
    }

    public static Entry decode(CompoundTag entryTag, UUID session) {
        long spawnedAtTick = entryTag.getLongOr("SpawnedAt", 0L);
        int durationTicks = entryTag.contains("DurationTicks")
                ? entryTag.getIntOr("DurationTicks", 0)
                : DEFAULT_DURATION_TICKS;
        int corpseDurationTicks = entryTag.contains("CorpseDurationTicks")
                ? entryTag.getIntOr("CorpseDurationTicks", 0)
                : MobRagdollLaunchOptions.DEFAULT_CORPSE_DURATION_TICKS;
        CompoundTag posTag = entryTag.getCompoundOrEmpty("PreRagdollPos");
        Vec3 preRagdollPos = new Vec3(posTag.getDoubleOr("X", 0.0), posTag.getDoubleOr("Y", 0.0), posTag.getDoubleOr("Z", 0.0));
        ListTag partsTag = entryTag.getListOrEmpty("Parts");
        Map<String, PartInfo> partInfos = new HashMap<>();
        Map<String, UUID> partIds = new HashMap<>();
        for (int j = 0; j < partsTag.size(); j++) {
            CompoundTag partTag = partsTag.getCompoundOrEmpty(j);
            String name = partTag.getStringOr("Name", "");
            MobPartRole role = MobPartRole.valueOf(partTag.getStringOr("Role", "").toUpperCase(java.util.Locale.ROOT));
            float pivotX = partTag.getFloatOr("PivotX", 0.0F);
            float pivotY = partTag.getFloatOr("PivotY", 0.0F);
            float pivotZ = partTag.getFloatOr("PivotZ", 0.0F);
            float centerX = partTag.getFloatOr("CenterX", 0.0F);
            float centerY = partTag.getFloatOr("CenterY", 0.0F);
            float centerZ = partTag.getFloatOr("CenterZ", 0.0F);
            float rotQx = partTag.getFloatOr("RotQx", 0.0F);
            float rotQy = partTag.getFloatOr("RotQy", 0.0F);
            float rotQz = partTag.getFloatOr("RotQz", 0.0F);
            float rotQw = partTag.contains("RotQw") ? partTag.getFloatOr("RotQw", 0.0F) : 1.0F;
            partInfos.put(name, new PartInfo(role, pivotX, pivotY, pivotZ, centerX, centerY, centerZ,
                    rotQx, rotQy, rotQz, rotQw));
            if (partTag.read("LimbId", UUIDUtil.CODEC).isPresent() || partTag.read("SubLevelId", UUIDUtil.CODEC).isPresent()) {
                partIds.put(name, partTag.read(partTag.read("LimbId", UUIDUtil.CODEC).isPresent() ? "LimbId" : "SubLevelId", UUIDUtil.CODEC).orElseThrow());
            }
        }
        boolean mobless = entryTag.getBooleanOr("Mobless", false);
        return new Entry(session, entryTag.read("EntityId", UUIDUtil.CODEC).orElseThrow(), spawnedAtTick, durationTicks, corpseDurationTicks,
                entryTag.getBooleanOr("FallApartOnDeath", false), preRagdollPos, partInfos, partIds, mobless);
    }

    public record Entry(UUID sessionId, UUID sourceId, long spawnedAtTick, int durationTicks,
                        int corpseDurationTicks, boolean fallApartOnDeath, Vec3 preRagdollPos,
                        Map<String, PartInfo> partInfos, Map<String, UUID> partIds, boolean mobless) {
        public Entry {
            partInfos = Map.copyOf(partInfos);
            partIds = Map.copyOf(partIds);
        }
    }

    public record PartInfo(MobPartRole role, float pivotX, float pivotY, float pivotZ,
                            float centerX, float centerY, float centerZ,
                            float rotQx, float rotQy, float rotQz, float rotQw) {
    }
}
