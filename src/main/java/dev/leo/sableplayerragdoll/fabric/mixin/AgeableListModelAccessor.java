package dev.leo.sableplayerragdoll.fabric.mixin;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AgeableListModel.class)
public interface AgeableListModelAccessor {
   @Accessor("scaleHead")
   boolean sablePlayerRagdoll$scaleHead();

   @Accessor("babyYHeadOffset")
   float sablePlayerRagdoll$babyYHeadOffset();

   @Accessor("babyZHeadOffset")
   float sablePlayerRagdoll$babyZHeadOffset();

   @Accessor("babyHeadScale")
   float sablePlayerRagdoll$babyHeadScale();

   @Accessor("babyBodyScale")
   float sablePlayerRagdoll$babyBodyScale();

   @Accessor("bodyYOffset")
   float sablePlayerRagdoll$bodyYOffset();

   @Invoker("headParts")
   Iterable<ModelPart> sablePlayerRagdoll$headParts();

   @Invoker("bodyParts")
   Iterable<ModelPart> sablePlayerRagdoll$bodyParts();
}
