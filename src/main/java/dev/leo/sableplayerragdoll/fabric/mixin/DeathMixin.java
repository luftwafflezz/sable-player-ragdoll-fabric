package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.fabric.SablePlayerRagdollFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

@Mixin({LivingEntity.class, ServerPlayer.class})
public abstract class DeathMixin {
   @Inject(method = "die", at = @At("HEAD"))
   private void sablePlayerRagdoll$onDeath(DamageSource source, CallbackInfo ci) {
      SablePlayerRagdollFabric.onLivingDeath((LivingEntity) (Object) this, source);
   }
}
