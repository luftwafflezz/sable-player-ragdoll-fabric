package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerPoseMixin {
   @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
   private void sablePlayerRagdoll$standWhileRagdolled(CallbackInfo ci) {
      Player self = (Player) (Object) this;
      if (self.level().isClientSide() && self.getVehicle() instanceof RagdollSeatEntity) {
         self.setPose(Pose.STANDING);
         ci.cancel();
      }
   }
}
