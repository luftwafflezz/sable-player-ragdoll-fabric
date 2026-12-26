package dev.leo.sableplayerragdoll.neoforge.client;

import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public final class RagdollPartRenderState extends BlockEntityRenderState {
   RagdollPartBlockEntity.BodyPart bodyPart = RagdollPartBlockEntity.BodyPart.TORSO;
   boolean hidden;
   @Nullable
   AvatarRenderer<AbstractClientPlayer> renderer;
   @Nullable
   AvatarRenderState player;
   /** Only for Curios, whose item renderers ask for the block's items and their wearer. */
   @Nullable
   RagdollPartBlockEntity curiosSource;
   @Nullable
   LivingEntity curiosWearer;
}
