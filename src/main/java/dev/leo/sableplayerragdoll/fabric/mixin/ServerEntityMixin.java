package dev.leo.sableplayerragdoll.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.leo.sableplayerragdoll.mob.MobRagdollAssembly;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
   @Shadow @Final private Entity entity;

   // Fabric START_TRACKING fires before the spawn packet, when the client does not know the entity yet.
   @Inject(method = "addPairing", at = @At("TAIL"))
   private void sablePlayerRagdoll$afterStartTracking(ServerPlayer player, CallbackInfo ci) {
      MobRagdollAssembly.syncClientSourceState(player, this.entity);
   }
}
