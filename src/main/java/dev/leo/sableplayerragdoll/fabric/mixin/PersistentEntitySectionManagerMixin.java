package dev.leo.sableplayerragdoll.fabric.mixin;

import dev.leo.sableplayerragdoll.fabric.SablePlayerRagdollFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
   @Inject(method = "addEntity", at = @At("HEAD"))
   private void sablePlayerRagdoll$onEntityJoin(EntityAccess access, boolean loadedFromDisk, CallbackInfoReturnable<Boolean> cir) {
      if (access instanceof Entity entity) SablePlayerRagdollFabric.onEntityJoinLevel(entity, loadedFromDisk);
   }
}
