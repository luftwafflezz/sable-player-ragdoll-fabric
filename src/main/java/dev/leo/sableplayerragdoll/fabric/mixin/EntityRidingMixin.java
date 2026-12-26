package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.fabric.SablePlayerRagdollFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public abstract class EntityRidingMixin {
   @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
   private void sablePlayerRagdoll$onMount(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
      if (!SablePlayerRagdollFabric.allowMount((Entity) (Object) this, vehicle)) cir.setReturnValue(false);
   }

   @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
   private void sablePlayerRagdoll$onDismount(CallbackInfo ci) {
      Entity self = (Entity) (Object) this;
      if (self.getVehicle() != null && !SablePlayerRagdollFabric.allowDismount(self)) ci.cancel();
   }

   @Inject(method = "rideTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V", shift = At.Shift.AFTER))
   private void sablePlayerRagdoll$afterRiderTick(CallbackInfo ci) {
      SablePlayerRagdollFabric.onEntityTicked((Entity) (Object) this);
   }
}
