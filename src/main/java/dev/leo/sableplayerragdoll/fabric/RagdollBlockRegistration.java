package dev.leo.sableplayerragdoll.fabric;

import net.minecraft.core.Registry;
import dev.leo.sableplayerragdoll.block.RagdollPartBlock;
import dev.leo.sableplayerragdoll.block.RagdollSeatBlock;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.entity.RagdollDollEntity;
import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public final class RagdollBlockRegistration {
   public static final RagdollSeatBlock RAGDOLL_SEAT = register(BuiltInRegistries.BLOCK, "ragdoll_seat", new RagdollSeatBlock(Properties.of().mapColor(MapColor.NONE).strength(2.0F).noOcclusion().noLootTable().noTerrainParticles())
   );
   public static final RagdollPartBlock RAGDOLL_PART = register(BuiltInRegistries.BLOCK, "ragdoll_part", new RagdollPartBlock(Properties.of().mapColor(MapColor.COLOR_GRAY).strength(-1.0F, 3600000.0F).sound(SoundType.EMPTY).noOcclusion().noLootTable().noTerrainParticles())
   );
   public static final BlockEntityType<RagdollPartBlockEntity> RAGDOLL_PART_BLOCK_ENTITY = register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "ragdoll_part", BlockEntityType.Builder.of(RagdollPartBlockEntity::new, RAGDOLL_PART).build(null)
   );
   public static final EntityType<RagdollSeatEntity> RAGDOLL_SEAT_ENTITY = register(BuiltInRegistries.ENTITY_TYPE, "ragdoll_seat", Builder.<RagdollSeatEntity>of(RagdollSeatEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.35F)
            .passengerAttachments(0.1F)
            .alwaysUpdateVelocity(false)
            .build("sable_player_ragdoll:ragdoll_seat")
   );
   public static final EntityType<RagdollDollEntity> RAGDOLL_DOLL_ENTITY = register(BuiltInRegistries.ENTITY_TYPE, "ragdoll_doll", Builder.<RagdollDollEntity>of(RagdollDollEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sable_player_ragdoll:ragdoll_doll")
   );
   public static final SoundEvent RAGDOLL_IMPACT_SOUND = register(BuiltInRegistries.SOUND_EVENT, "ragdoll_impact", SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("sable_player_ragdoll", "ragdoll_impact"))
   );
   public static final SoundEvent RAGDOLL_SMALL_IMPACT_SOUND = register(BuiltInRegistries.SOUND_EVENT, "ragdoll_small_impact", SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("sable_player_ragdoll", "ragdoll_small_impact"))
   );

   private RagdollBlockRegistration() {
   }

   /** Loads this class, which registers everything above. */
   public static void init() {
   }

   private static <V, T extends V> T register(Registry<V> registry, String name, T value) {
      return Registry.register(registry, ResourceLocation.fromNamespaceAndPath("sable_player_ragdoll", name), value);
   }
}
