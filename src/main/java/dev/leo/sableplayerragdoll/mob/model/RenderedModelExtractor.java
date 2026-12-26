package dev.leo.sableplayerragdoll.mob.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.Box;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.ExtractedPart;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.PartRole;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.Pose;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.TexturedQuad;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.Vertex;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class RenderedModelExtractor {
    private RenderedModelExtractor() {
    }

    public static ExtractedMobModel extract(EntityModel<?> model) {
        return extract(model, false);
    }

    public static ExtractedMobModel extractAnimated(EntityModel<?> model) {
        return extract(model, true);
    }

    private static ExtractedMobModel extract(EntityModel<?> model, boolean animated) {
        Map<String, ExtractedPart> parts = new LinkedHashMap<>();
        collectPart("root", null, model.root(), parts, new PoseStack(), animated);
        return new ExtractedMobModel(model.getClass().getSimpleName(), List.copyOf(parts.values()));
    }

    private static void collectPart(
            String name,
            String parentName,
            ModelPart part,
            Map<String, ExtractedPart> parts,
            PoseStack parentPose,
            boolean animated
    ) {
        if (parts.containsKey(name) || !part.visible) {
            return;
        }

        List<TexturedQuad> quads = capturePartQuads(part, parentPose, animated);
        List<Box> boxes = boxes(quads);
        Map<String, ModelPart> children = part.children;
        boolean structuralContainer = boxes.isEmpty() && !children.isEmpty();
        String childParentName = parentName;
        if (!structuralContainer) {
            PartRole role = inferRole(name);
            Pose pose = transformedPose(parentPose, part, animated);
            boolean attachment = inferAttachment(name, role, boxes);
            String inferredParent = parentName != null ? parentName : inferParent(role);
            parts.put(name, new ExtractedPart(name, inferredParent, role, attachment, pose, boxes, quads));
            childParentName = name;
        }

        parentPose.pushPose();
        applyPose(parentPose, part, animated);
        for (Map.Entry<String, ModelPart> child : children.entrySet()) {
            collectPart(child.getKey(), childParentName, child.getValue(), parts, parentPose, animated);
        }
        parentPose.popPose();
    }

    private static List<TexturedQuad> capturePartQuads(ModelPart part, PoseStack parentPose, boolean animated) {
        List<ModelPart.Cube> cubes = part.cubes;
        if (cubes.isEmpty() || part.skipDraw) {
            return List.of();
        }

        PoseStack poseStack = copyPoseStack(parentPose);
        applyPose(poseStack, part, animated);
        CapturingVertexConsumer consumer = new CapturingVertexConsumer();
        for (ModelPart.Cube cube : cubes) {
            cube.compile(poseStack.last(), consumer, 0xF000F0, 0, -1);
        }
        return consumer.quads();
    }

    private static PoseStack copyPoseStack(PoseStack source) {
        PoseStack copy = new PoseStack();
        copy.last().pose().set(source.last().pose());
        copy.last().normal().set(source.last().normal());
        return copy;
    }

    private static Pose transformedPose(PoseStack parentPose, ModelPart part, boolean animated) {
        PoseStack poseStack = copyPoseStack(parentPose);
        applyPose(poseStack, part, animated);
        Matrix4f matrix = poseStack.last().pose();
        Vector3f origin = matrix.transformPosition(0.0F, 0.0F, 0.0F, new Vector3f());
        org.joml.Quaternionf rot = matrix.getNormalizedRotation(new org.joml.Quaternionf());
        return new Pose(origin.x() * 16.0F, origin.y() * 16.0F, origin.z() * 16.0F, rot.x(), rot.y(), rot.z(), rot.w());
    }

    private static void applyPose(PoseStack poseStack, ModelPart part, boolean animated) {
        float x;
        float y;
        float z;
        float xRot;
        float yRot;
        float zRot;
        if (animated) {
            x = part.x;
            y = part.y;
            z = part.z;
            xRot = part.xRot;
            yRot = part.yRot;
            zRot = part.zRot;
        } else {
            PartPose pose = part.getInitialPose();
            x = pose.x();
            y = pose.y();
            z = pose.z();
            xRot = pose.xRot();
            yRot = pose.yRot();
            zRot = pose.zRot();
        }
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        if (xRot != 0.0F || yRot != 0.0F || zRot != 0.0F) {
            poseStack.rotate(new org.joml.Quaternionf().rotationZYX(zRot, yRot, xRot));
        }
        if (part.xScale != 1.0F || part.yScale != 1.0F || part.zScale != 1.0F) {
            poseStack.scale(part.xScale, part.yScale, part.zScale);
        }
    }

    private static List<Box> boxes(List<TexturedQuad> quads) {
        if (quads.isEmpty()) {
            return List.of();
        }
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;
        for (TexturedQuad quad : quads) {
            for (Vertex vertex : quad.vertices()) {
                minX = Math.min(minX, vertex.x());
                minY = Math.min(minY, vertex.y());
                minZ = Math.min(minZ, vertex.z());
                maxX = Math.max(maxX, vertex.x());
                maxY = Math.max(maxY, vertex.y());
                maxZ = Math.max(maxZ, vertex.z());
            }
        }
        if (!Float.isFinite(minX)) {
            return List.of();
        }
        return List.of(new Box(minX, minY, minZ, maxX - minX, maxY - minY, maxZ - minZ, -1, -1));
    }

    private static PartRole inferRole(String partName) {
        String name = partName.toLowerCase(Locale.ROOT);
        if (containsAny(name, "head", "skull")) return PartRole.HEAD;
        if (containsAny(name, "body", "torso", "chest", "abdomen")) return PartRole.TORSO;
        if (containsAny(name, "arm", "hand")) return PartRole.ARM;
        if (containsAny(name, "leg", "foot", "hoof")) return PartRole.LEG;
        if (name.contains("wing")) return PartRole.WING;
        if (name.contains("tail")) return PartRole.TAIL;
        if (containsAny(name, "horn", "antler")) return PartRole.HORN;
        if (name.contains("ear")) return PartRole.EAR;
        if (containsAny(name, "beak", "nose", "snout", "mouth", "jaw", "hat", "rim", "red_thing", "comb", "jacket", "mane")) {
            return PartRole.DECORATION;
        }
        return PartRole.UNKNOWN;
    }

    private static boolean inferAttachment(String partName, PartRole role, List<Box> boxes) {
        String name = partName.toLowerCase(Locale.ROOT);
        if (containsAny(name, "beak", "nose", "snout", "mouth", "jaw", "hat", "rim", "red_thing", "comb", "jacket", "mane")) {
            return true;
        }
        if (role == PartRole.HORN || role == PartRole.EAR || role == PartRole.DECORATION) {
            return true;
        }
        if (boxes.size() == 1) {
            Box box = boxes.getFirst();
            float volume = Math.abs(box.width() * box.height() * box.depth());
            return volume > 0.0F && volume <= 12.0F;
        }
        return false;
    }

    private static String inferParent(PartRole role) {
        return switch (role) {
            case ARM, LEG, WING, TAIL -> "body";
            case HORN, EAR, DECORATION -> "head";
            default -> null;
        };
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static final class CapturingVertexConsumer implements VertexConsumer {
        private final List<Vertex> vertices = new ArrayList<>(4);
        private final List<TexturedQuad> quads = new ArrayList<>();
        private float u;
        private float v;
        private float normalX;
        private float normalY;
        private float normalZ;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.vertices.add(new Vertex(x * 16.0F, y * 16.0F, z * 16.0F, this.u, this.v));
            if (this.vertices.size() == 4) {
                this.quads.add(new TexturedQuad(List.copyOf(this.vertices), this.normalX, this.normalY, this.normalZ));
                this.vertices.clear();
            }
            return this;
        }

        @Override
        public void addVertex(
                float x,
                float y,
                float z,
                int color,
                float u,
                float v,
                int packedOverlay,
                int packedLight,
                float normalX,
                float normalY,
                float normalZ
        ) {
            this.normalX = normalX;
            this.normalY = normalY;
            this.normalZ = normalZ;
            this.vertices.add(new Vertex(x * 16.0F, y * 16.0F, z * 16.0F, u, v));
            if (this.vertices.size() == 4) {
                this.quads.add(new TexturedQuad(
                        List.copyOf(this.vertices),
                        this.normalX,
                        this.normalY,
                        this.normalZ));
                this.vertices.clear();
            }
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.u = u;
            this.v = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.normalX = x;
            this.normalY = y;
            this.normalZ = z;
            return this;
        }

        private List<TexturedQuad> quads() {
            return List.copyOf(this.quads);
        }
    }
}
