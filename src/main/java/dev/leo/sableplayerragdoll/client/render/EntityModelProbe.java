package dev.leo.sableplayerragdoll.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Finds out how a renderer would draw an entity, without drawing it. Renderers choose between adult, baby and variant
 * models while they submit, so this is the only way to learn which model is in use.
 */
public final class EntityModelProbe extends SubmitNodeCollectorAdapter {
   @Nullable
   private Result result;

   private EntityModelProbe() {
   }

   @Nullable
   public static <S extends LivingEntityRenderState> Result probe(LivingEntityRenderer<?, S, ?> renderer, S state, CameraRenderState camera) {
      EntityModelProbe probe = new EntityModelProbe();
      renderer.submit(state, new PoseStack(), probe, camera);
      return probe.result;
   }

   @Override
   public <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int light, int overlay, int tint, @Nullable UvMapping uvMapping, int outlineColor) {
      if (this.result == null && model instanceof EntityModel<?> entityModel) {
         Vector3f scale = poseStack.last().pose().getScale(new Vector3f());
         float average = (Math.abs(scale.x) + Math.abs(scale.y) + Math.abs(scale.z)) / 3.0F;
         this.result = new Result(entityModel, overlay, tint, Float.isFinite(average) && average > 1.0E-4F ? average : 1.0F);
      }
   }

   public record Result(EntityModel<?> model, int overlay, int tint, float scale) {
   }
}
