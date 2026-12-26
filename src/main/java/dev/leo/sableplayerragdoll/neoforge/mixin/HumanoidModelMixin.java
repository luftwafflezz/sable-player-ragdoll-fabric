package dev.leo.sableplayerragdoll.neoforge.mixin;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import dev.leo.sableplayerragdoll.neoforge.client.RagdollGrabState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
   @Shadow public ModelPart leftArm;
   @Shadow public ModelPart rightArm;
   @Shadow public ModelPart head;

   @Inject(at = @At("RETURN"), method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V")
   private void onSetupAnim(HumanoidRenderState state, CallbackInfo ci) {
      if (!(state instanceof AvatarRenderState avatar) || Minecraft.getInstance().level == null) return;
      if (!(Minecraft.getInstance().level.getEntity(avatar.id) instanceof Player player) || !RagdollGrabState.isGrabbing(player.getUUID())) return;
      if (Minecraft.getInstance().isPaused()) return;

      leftArm.zRot = 0.0f;
      rightArm.zRot = 0.0f;
      leftArm.xRot = (float) Math.toRadians(-80.0) + head.xRot;
      rightArm.xRot = (float) Math.toRadians(-80.0) + head.xRot;
      leftArm.yRot = (float) Math.toRadians(15.0);
      rightArm.yRot = (float) Math.toRadians(-15.0);
   }
}
