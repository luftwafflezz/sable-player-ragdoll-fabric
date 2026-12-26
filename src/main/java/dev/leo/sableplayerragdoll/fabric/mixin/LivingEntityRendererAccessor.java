package dev.leo.sableplayerragdoll.fabric.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.List;

@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererAccessor {
   @Accessor("layers")
   List<RenderLayer<?, ?>> getLayers();

   @Invoker("scale")
   void sablePlayerRagdoll$scale(LivingEntity entity, PoseStack poseStack, float partialTick);

   @Invoker("getWhiteOverlayProgress")
   float sablePlayerRagdoll$whiteOverlayProgress(LivingEntity entity, float partialTick);
}
