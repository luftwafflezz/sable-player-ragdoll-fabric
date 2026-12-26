package dev.leo.sableplayerragdoll.mob;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import dev.leo.sableplayerragdoll.SablePlayerRagdoll;
import dev.leo.sableplayerragdoll.mob.block.MobRagdollPartBlock;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class MobRagdollBlocks {
    public static final MobRagdollPartBlock MOB_RAGDOLL_PART = register(BuiltInRegistries.BLOCK, "mob_ragdoll_part", new MobRagdollPartBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(-1.0F, 0.0F)
                    .sound(SoundType.EMPTY)
                    .noOcclusion()
                    .noLootTable()
                    .noTerrainParticles())
    );
    public static final BlockEntityType<MobRagdollPartBlockEntity> MOB_RAGDOLL_PART_ENTITY = register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "mob_ragdoll_part", BlockEntityType.Builder.of(MobRagdollPartBlockEntity::new, MOB_RAGDOLL_PART).build(null)
    );

    private MobRagdollBlocks() {
    }

    /** Loads this class, which registers everything above. */
    public static void init() {
    }

    private static <V, T extends V> T register(Registry<V> registry, String name, T value) {
        return Registry.register(registry, ResourceLocation.fromNamespaceAndPath(SablePlayerRagdoll.MOD_ID, name), value);
    }
}
