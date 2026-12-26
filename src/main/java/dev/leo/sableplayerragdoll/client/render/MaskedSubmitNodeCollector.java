package dev.leo.sableplayerragdoll.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemDisplayContext;
import org.jspecify.annotations.Nullable;

/**
 * Passes submissions on, but draws only one limb of each submitted model.
 * Models are posed when they are drawn, not when they are submitted, so the limb has to be picked at that point too.
 */
public final class MaskedSubmitNodeCollector extends SubmitNodeCollectorAdapter {
   private final OrderedSubmitNodeCollector target;
   private final SubmitNodeCollector root;
   private final ModelMask mask;
   private final boolean drawLooseGeometry;

   /** @param drawLooseGeometry whether items, blocks and other geometry without a model belong to this limb */
   public MaskedSubmitNodeCollector(SubmitNodeCollector target, ModelMask mask, boolean drawLooseGeometry) {
      this(target, target, mask, drawLooseGeometry);
   }

   private MaskedSubmitNodeCollector(OrderedSubmitNodeCollector target, SubmitNodeCollector root, ModelMask mask, boolean drawLooseGeometry) {
      this.target = target;
      this.root = root;
      this.mask = mask;
      this.drawLooseGeometry = drawLooseGeometry;
   }

   @Override
   public OrderedSubmitNodeCollector order(int order) {
      return new MaskedSubmitNodeCollector(this.root.order(order), this.root, this.mask, this.drawLooseGeometry);
   }

   @Override
   public <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int light, int overlay, int tint, @Nullable UvMapping uvMapping, int outlineColor) {
      if (!this.mask.draws(model)) {
         return;
      }
      this.target.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
         VertexConsumer vertices = uvMapping == null ? buffer : uvMapping.wrap(buffer);
         List<ModelPart> parts = model.allParts();
         boolean[] visible = new boolean[parts.size()];
         boolean[] skipDraw = new boolean[parts.size()];
         for (int i = 0; i < visible.length; i++) {
            visible[i] = parts.get(i).visible;
            skipDraw[i] = parts.get(i).skipDraw;
         }
         try {
            model.setupAnim(state);
            this.mask.apply(model);
            PoseStack stack = new PoseStack();
            stack.last().set(pose);
            model.renderToBuffer(stack, vertices, light, overlay, tint);
         } finally {
            for (int i = 0; i < visible.length; i++) {
               parts.get(i).visible = visible[i];
               parts.get(i).skipDraw = skipDraw[i];
            }
         }
      });
   }

   @Override
   public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState state, int outlineColor) {
      if (this.drawLooseGeometry) this.target.submitMovingBlock(poseStack, state, outlineColor);
   }

   @Override
   public void submitBlockModel(PoseStack poseStack, RenderType renderType, List<BlockStateModelPart> parts, int[] tintLayers, int light, int overlay, int outlineColor) {
      if (this.drawLooseGeometry) this.target.submitBlockModel(poseStack, renderType, parts, tintLayers, light, overlay, outlineColor);
   }

   @Override
   public void submitItem(PoseStack poseStack, ItemDisplayContext context, int light, int overlay, int outlineColor, int[] tintLayers, ItemQuads quads, ItemStackRenderState.FoilType foil) {
      if (this.drawLooseGeometry) this.target.submitItem(poseStack, context, light, overlay, outlineColor, tintLayers, quads, foil);
   }

   @Override
   public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
      if (this.drawLooseGeometry) this.target.submitCustomGeometry(poseStack, renderType, renderer);
   }

   public interface ModelMask {
      /** Whether any of this model belongs to the limb. */
      boolean draws(Model<?> model);

      /** Hides everything else. Called after the model was posed; visibility is put back after drawing. */
      void apply(Model<?> model);
   }
}
