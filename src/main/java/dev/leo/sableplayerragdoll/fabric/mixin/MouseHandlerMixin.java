package dev.leo.sableplayerragdoll.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.leo.sableplayerragdoll.fabric.client.RagdollGrabClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
   @Shadow @Final private Minecraft minecraft;

   @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
   private void sablePlayerRagdoll$blockScroll(long window, double x, double y, CallbackInfo ci) {
      if (this.minecraft.screen == null && RagdollGrabClient.blocksScroll()) ci.cancel();
   }
}
