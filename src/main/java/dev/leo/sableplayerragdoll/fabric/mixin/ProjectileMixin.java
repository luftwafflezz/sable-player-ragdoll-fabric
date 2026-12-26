package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.fabric.SablePlayerRagdollFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {
   @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"), cancellable = true)
   private void sablePlayerRagdoll$onImpact(HitResult hit, CallbackInfoReturnable<ProjectileDeflection> cir) {
      if (SablePlayerRagdollFabric.onProjectileImpact((Projectile) (Object) this, hit)) cir.setReturnValue(ProjectileDeflection.NONE);
   }
}
