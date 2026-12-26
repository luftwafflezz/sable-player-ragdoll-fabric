package dev.leo.sableplayerragdoll.mob.api;

import dev.leo.sableplayerragdoll.api.CancellableRagdollEvent;
import dev.leo.sableplayerragdoll.api.RagdollEventFactory;
import net.fabricmc.fabric.api.event.Event;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class MobRagdollStartEvent extends CancellableRagdollEvent {
    public static final Event<Consumer<MobRagdollStartEvent>> EVENT = RagdollEventFactory.createCancellable();

    private final LivingEntity entity;
    private Vec3 velocity;

    public MobRagdollStartEvent(LivingEntity entity, Vec3 velocity) {
        this.entity = entity;
        this.velocity = velocity;
    }

    public LivingEntity entity() {
        return this.entity;
    }

    public Vec3 velocity() {
        return this.velocity;
    }

    public void setVelocity(Vec3 velocity) {
        this.velocity = velocity;
    }
}
