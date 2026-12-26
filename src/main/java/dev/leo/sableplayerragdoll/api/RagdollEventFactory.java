package dev.leo.sableplayerragdoll.api;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/** Creates the Fabric events behind the ragdoll event classes. */
public final class RagdollEventFactory {
   private RagdollEventFactory() {
   }

   public static <T> Event<Consumer<T>> create() {
      return EventFactory.createArrayBacked(Consumer.class, listeners -> event -> {
         for (Consumer<T> listener : listeners) {
            listener.accept(event);
         }
      });
   }

   /** Once a listener cancels the event, later listeners are not called. */
   public static <T extends CancellableRagdollEvent> Event<Consumer<T>> createCancellable() {
      return EventFactory.createArrayBacked(Consumer.class, listeners -> event -> {
         for (Consumer<T> listener : listeners) {
            listener.accept(event);
            if (event.isCanceled()) return;
         }
      });
   }
}
