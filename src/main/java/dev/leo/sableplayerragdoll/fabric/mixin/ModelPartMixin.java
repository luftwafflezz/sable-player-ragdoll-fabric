package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.mob.model.RagdollModelPart;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin implements RagdollModelPart {
   @Shadow @Final @Mutable private List<ModelPart.Cube> cubes;
   @Shadow @Final private Map<String, ModelPart> children;
   @Unique private String sablePlayerRagdoll$name;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void sablePlayerRagdoll$nameChildren(List<ModelPart.Cube> cubes, Map<String, ModelPart> children, CallbackInfo ci) {
      children.forEach((name, child) -> ((ModelPartMixin) (Object) child).sablePlayerRagdoll$name = name);
   }

   @Override
   public String sablePlayerRagdoll$name() {
      return this.sablePlayerRagdoll$name;
   }

   @Override
   public List<ModelPart.Cube> sablePlayerRagdoll$cubes() {
      return this.cubes;
   }

   @Override
   public void sablePlayerRagdoll$setCubes(List<ModelPart.Cube> cubes) {
      this.cubes = cubes;
   }

   @Override
   public Map<String, ModelPart> sablePlayerRagdoll$children() {
      return this.children;
   }
}
