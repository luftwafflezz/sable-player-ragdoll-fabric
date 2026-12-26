package dev.leo.sableplayerragdoll.mob.client;

import dev.leo.sableplayerragdoll.mob.model.RagdollModelPart;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;

final class ModelPartMask {
    private ModelPartMask() {
    }

    static SavedPart save(ModelPart part) {
        return new SavedPart(part, part.x, part.y, part.z, part.xRot, part.yRot, part.zRot, part.visible, cubes(part));
    }

    static void hideCubes(ModelPart part) {
        setCubes(part, List.of());
    }

    static void resetToInitialPose(ModelPart part) {
        var initial = part.getInitialPose();
        part.x = initial.x;
        part.y = initial.y;
        part.z = initial.z;
        part.xRot = initial.xRot;
        part.yRot = initial.yRot;
        part.zRot = initial.zRot;
    }

    private static List<ModelPart.Cube> cubes(ModelPart part) {
        return RagdollModelPart.of(part).sablePlayerRagdoll$cubes();
    }

    private static void setCubes(ModelPart part, List<ModelPart.Cube> cubes) {
        RagdollModelPart.of(part).sablePlayerRagdoll$setCubes(cubes);
    }

    record SavedPart(ModelPart part, float x, float y, float z,
                     float xRot, float yRot, float zRot,
                     boolean visible, List<ModelPart.Cube> cubes) {
        void restore() {
            this.part.x = this.x;
            this.part.y = this.y;
            this.part.z = this.z;
            this.part.xRot = this.xRot;
            this.part.yRot = this.yRot;
            this.part.zRot = this.zRot;
            this.part.visible = this.visible;
            setCubes(this.part, this.cubes);
        }
    }
}
