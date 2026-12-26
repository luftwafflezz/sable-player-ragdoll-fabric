package dev.leo.sableplayerragdoll.mob.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;

final class MobRagdollQuadRenderer {
    private static final Identifier PLACEHOLDER_TEXTURE = Identifier.withDefaultNamespace("textures/block/light_blue_stained_glass.png");

    private MobRagdollQuadRenderer() {
    }

    static void submit(MobRagdollPartRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        Bounds bounds = bounds(state.quads);
        List<MobRagdollPartBlockEntity.Quad> quads = state.quads;
        int light = state.lightCoords;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        // Block space has X and Y the other way around than model space
        Quaternionf rotation = new Quaternionf(-state.rotation.x, -state.rotation.y, state.rotation.z, state.rotation.w);
        poseStack.rotate(rotation);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(state.texture), (pose, vertices) -> {
            for (MobRagdollPartBlockEntity.Quad quad : quads) {
                for (MobRagdollPartBlockEntity.Vertex vertex : quad.vertices()) {
                    vertices.addVertex(pose,
                                    -(vertex.x() - bounds.centerX()) / 16.0F,
                                    -(vertex.y() - bounds.centerY()) / 16.0F,
                                    (vertex.z() - bounds.centerZ()) / 16.0F)
                            .setColor(-1)
                            .setUv(vertex.u(), vertex.v())
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(light)
                            .setNormal(pose, -quad.normalX(), -quad.normalY(), quad.normalZ());
                }
            }
        });
        poseStack.popPose();
    }

    /** A glass box, shown while the shape of a part is not known. */
    static void submitPlaceholder(MobRagdollPartRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        int light = state.lightCoords;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(state.xSize, state.ySize, state.zSize);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(PLACEHOLDER_TEXTURE), (pose, vertices) -> {
            for (Direction side : Direction.values()) {
                Quaternionf rotation = side.getRotation();
                corner(pose, vertices, rotation, side, light, 0.0F, 0.0F);
                corner(pose, vertices, rotation, side, light, 0.0F, 1.0F);
                corner(pose, vertices, rotation, side, light, 1.0F, 1.0F);
                corner(pose, vertices, rotation, side, light, 1.0F, 0.0F);
            }
        });
        poseStack.popPose();
    }

    private static void corner(PoseStack.Pose pose, VertexConsumer vertices, Quaternionf rotation, Direction side, int light, float u, float v) {
        org.joml.Vector3f position = rotation.transform(new org.joml.Vector3f(u - 0.5F, 0.5F, v - 0.5F));
        vertices.addVertex(pose, position.x, position.y, position.z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, side.getStepX(), side.getStepY(), side.getStepZ());
    }

    static Bounds bounds(List<MobRagdollPartBlockEntity.Quad> quads) {
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;
        for (MobRagdollPartBlockEntity.Quad quad : quads) {
            for (MobRagdollPartBlockEntity.Vertex vertex : quad.vertices()) {
                minX = Math.min(minX, vertex.x());
                minY = Math.min(minY, vertex.y());
                minZ = Math.min(minZ, vertex.z());
                maxX = Math.max(maxX, vertex.x());
                maxY = Math.max(maxY, vertex.y());
                maxZ = Math.max(maxZ, vertex.z());
            }
        }
        if (!Float.isFinite(minX)) {
            return new Bounds(0.0F, 0.0F, 0.0F);
        }
        return new Bounds((minX + maxX) * 0.5F, (minY + maxY) * 0.5F, (minZ + maxZ) * 0.5F);
    }

    record Bounds(float centerX, float centerY, float centerZ) {
    }
}
