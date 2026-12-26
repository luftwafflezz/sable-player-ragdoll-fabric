package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.fabric.SablePlayerRagdollFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
   @Inject(method = "place", at = @At("HEAD"), cancellable = true)
   private void sablePlayerRagdoll$blockPlacing(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
      if (context.getPlayer() != null && SablePlayerRagdollFabric.isRagdolled(context.getPlayer())) cir.setReturnValue(InteractionResult.FAIL);
   }
}
