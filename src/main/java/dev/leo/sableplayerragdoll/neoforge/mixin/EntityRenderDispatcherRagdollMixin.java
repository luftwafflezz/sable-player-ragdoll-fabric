package dev.leo.sableplayerragdoll.neoforge.mixin;

import dev.leo.sableplayerragdoll.mob.MobRagdollAssembly;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherRagdollMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void splrmob$skipRagdollSourceRender(
            Entity entity, Frustum culler, double camX, double camY, double camZ, float partialTicks, CallbackInfoReturnable<Boolean> cir
    ) {
        if (entity instanceof LivingEntity living && MobRagdollAssembly.isConverted(living)) {
            cir.setReturnValue(false);
        }
    }
}
