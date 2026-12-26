package dev.leo.sableplayerragdoll.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.leo.sableplayerragdoll.fabric.SablePlayerRagdollFabricClient;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
   // The click still goes to the server; only the client-side prediction is skipped.
   @Inject(method = "performUseItemOn", at = @At("HEAD"), cancellable = true)
   private void sablePlayerRagdoll$skipPrediction(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
      if (SablePlayerRagdollFabricClient.blocksItemUse(player.level(), hit.getBlockPos())) cir.setReturnValue(InteractionResult.PASS);
   }
}
