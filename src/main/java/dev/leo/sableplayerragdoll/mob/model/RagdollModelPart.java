package dev.leo.sableplayerragdoll.mob.model;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;

/** Access to the parts of {@link ModelPart} that ragdolls need. Implemented on every model part by a mixin. */
public interface RagdollModelPart {
    /** The name this part has in its parent, such as {@code right_hind_leg}, or null for a model root. */
    @Nullable
    String sablePlayerRagdoll$name();

    List<ModelPart.Cube> sablePlayerRagdoll$cubes();

    void sablePlayerRagdoll$setCubes(List<ModelPart.Cube> cubes);

    Map<String, ModelPart> sablePlayerRagdoll$children();

    static RagdollModelPart of(ModelPart part) {
        return (RagdollModelPart) (Object) part;
    }

    /**
     * Names a part that a model keeps in a field. The baked name comes first because Minecraft's own field names are
     * obfuscated outside a development environment.
     */
    static String nameOf(ModelPart part, String javaFieldName) {
        String baked = of(part).sablePlayerRagdoll$name();
        return baked != null ? baked : toPartName(javaFieldName);
    }

    private static String toPartName(String javaFieldName) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < javaFieldName.length(); i++) {
            char c = javaFieldName.charAt(i);
            if (Character.isUpperCase(c) && i > 0) {
                result.append('_');
            }
            result.append(Character.toLowerCase(c));
        }
        return result.toString();
    }
}
