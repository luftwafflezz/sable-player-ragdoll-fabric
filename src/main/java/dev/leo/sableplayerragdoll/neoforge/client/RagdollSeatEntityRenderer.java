package dev.leo.sableplayerragdoll.neoforge.client;

import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.NoopRenderer;

public final class RagdollSeatEntityRenderer extends NoopRenderer<RagdollSeatEntity> {
   public RagdollSeatEntityRenderer(Context context) {
      super(context);
   }
}
