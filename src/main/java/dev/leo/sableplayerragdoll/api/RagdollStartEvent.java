package dev.leo.sableplayerragdoll.api;

import net.fabricmc.fabric.api.event.Event;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

// Fired through EVENT before a player ragdoll is assembled.
// Cancel to prevent the launch. Modify velocity to redirect or rescale the launch.
public class RagdollStartEvent extends CancellableRagdollEvent {
   public static final Event<Consumer<RagdollStartEvent>> EVENT = RagdollEventFactory.createCancellable();

   private final ServerPlayer player;
   private Vec3 velocity;

   public RagdollStartEvent(ServerPlayer player, Vec3 velocity) {
      this.player = player;
      this.velocity = velocity;
   }

   public ServerPlayer player() {
      return this.player;
   }

   public Vec3 velocity() {
      return this.velocity;
   }

   public void setVelocity(Vec3 velocity) {
      this.velocity = velocity;
   }
}
