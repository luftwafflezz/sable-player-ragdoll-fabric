package dev.leo.sableplayerragdoll.physics;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Mutable per-entity NBT that is saved with the entity, standing in for NeoForge's {@code Entity#getPersistentData}. */
public final class RagdollPersistentData {
   // Copied both ways: entity saves are written off-thread while the live tag keeps changing.
   private static final AttachmentType<CompoundTag> DATA = AttachmentRegistry.createPersistent(
      ResourceLocation.fromNamespaceAndPath("sable_player_ragdoll", "data"),
      CompoundTag.CODEC.xmap(CompoundTag::copy, CompoundTag::copy)
   );

   private RagdollPersistentData() {
   }

   public static void init() {
   }

   public static CompoundTag get(Entity entity) {
      return entity.getAttachedOrCreate(DATA, CompoundTag::new);
   }
}
