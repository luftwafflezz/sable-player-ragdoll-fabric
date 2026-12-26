package dev.leo.sableplayerragdoll.mob;

import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class MobRagdollSavedData extends SavedData {
    private ListTag entries = new ListTag();
    private static final SavedDataType<MobRagdollSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("sable_player_ragdoll", "mob_ragdolls"), MobRagdollSavedData::new,
            CompoundTag.CODEC.xmap(MobRagdollSavedData::load, MobRagdollSavedData::save));

    public static ListTag legacyEntries(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE).entries.copy();
    }

    private static MobRagdollSavedData load(CompoundTag tag) {
        var data = new MobRagdollSavedData();
        data.entries = tag.getListOrEmpty("Entries").copy();
        return data;
    }

    private CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.put("Entries", entries.copy());
        return tag;
    }
}
