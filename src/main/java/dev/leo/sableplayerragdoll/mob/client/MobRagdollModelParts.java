package dev.leo.sableplayerragdoll.mob.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;

final class MobRagdollModelParts {
    private MobRagdollModelParts() {
    }

    static List<NamedModelPart> collectNamedParts(Model<?> model) {
        List<NamedModelPart> parts = new ArrayList<>();
        collectChildren(model.root(), parts);
        return parts;
    }

    static boolean matchesKeepNames(String partName, Set<String> keepNames) {
        if (keepNames.contains(partName)) return true;
        for (String keepName : keepNames) {
            if (partName.contains(keepName)) return true;
        }
        return false;
    }

    static boolean matchesAny(Model<?> model, Set<String> keepNames) {
        return collectNamedParts(model).stream().anyMatch(part -> matchesKeepNames(part.name(), keepNames));
    }

    private static void collectChildren(ModelPart parent, List<NamedModelPart> parts) {
        for (Map.Entry<String, ModelPart> child : parent.children.entrySet()) {
            parts.add(new NamedModelPart(child.getKey(), child.getValue()));
            collectChildren(child.getValue(), parts);
        }
    }

    record NamedModelPart(String name, ModelPart part) {
    }
}
