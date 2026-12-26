package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.physics.RagdollSeatingHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
   // Runs on the server thread before the player is saved. Fabric's DISCONNECT event can fire on a network thread.
   @Inject(method = "remove", at = @At("HEAD"))
   private void sablePlayerRagdoll$beforeLogout(ServerPlayer player, CallbackInfo ci) {
      RagdollSeatingHelper.unseatOnLogout(player);
   }
}
