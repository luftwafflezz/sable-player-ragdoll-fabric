package dev.leo.sableplayerragdoll.mob.client;

import dev.leo.sableplayerragdoll.mob.block.MobPartRole;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

public final class MobRagdollPartRenderState extends BlockEntityRenderState {
    boolean anchor;
    Identifier texture;
    List<MobRagdollPartBlockEntity.Quad> quads = List.of();
    Set<String> keepNames = Set.of();
    MobPartRole role = MobPartRole.OTHER;
    float scale = 1.0F;
    float xSize;
    float ySize;
    float zSize;
    final Quaternionf rotation = new Quaternionf();
    @Nullable
    LivingEntityRenderer<?, ?, ?> entityRenderer;
    @Nullable
    LivingEntityRenderState entityState;
}
