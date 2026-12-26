package dev.leo.sableplayerragdoll.api;

public abstract class CancellableRagdollEvent {
   private boolean canceled;

   public boolean isCanceled() {
      return this.canceled;
   }

   public void setCanceled(boolean canceled) {
      this.canceled = canceled;
   }
}
