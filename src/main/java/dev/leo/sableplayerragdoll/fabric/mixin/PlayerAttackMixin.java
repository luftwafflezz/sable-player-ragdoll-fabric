package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.fabric.SablePlayerRagdollFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@Mixin(Player.class)
public abstract class PlayerAttackMixin {
   @Inject(method = "attack", at = @At("HEAD"))
   private void sablePlayerRagdoll$onAttack(Entity target, CallbackInfo ci) {
      SablePlayerRagdollFabric.onAttackEntity((Player) (Object) this, target);
   }
}
