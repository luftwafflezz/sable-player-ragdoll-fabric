package dev.leo.sableplayerragdoll.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/** Ignores everything submitted to it, so that subclasses only handle what they need. */
public abstract class SubmitNodeCollectorAdapter implements SubmitNodeCollector {
   @Override
   public OrderedSubmitNodeCollector order(int order) {
      return this;
   }

   @Override
   public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {
   }

   @Override
   public void submitNameTag(PoseStack poseStack, @Nullable Vec3 attachment, int offset, Component name, boolean seeThrough, int light, CameraRenderState camera) {
   }

   @Override
   public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence text, boolean shadow, Font.DisplayMode mode, int light, int color, int background, int outline) {
   }

   @Override
   public void submitTextBackground(PoseStack poseStack, float x0, float y0, float x1, float y1, int color, Font.DisplayMode mode, int light) {
   }

   @Override
   public void submitFlame(PoseStack poseStack, EntityRenderState state, Quaternionf rotation) {
   }

   @Override
   public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {
   }

   @Override
   public <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int light, int overlay, int tint, @Nullable UvMapping uvMapping, int outlineColor) {
   }

   @Override
   public <S> void submitCrumblingOverlay(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int light, int overlay, int tint, ModelFeatureRenderer.CrumblingOverlay crumbling) {
   }

   @Override
   public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState state, int outlineColor) {
   }

   @Override
   public void submitBlockModel(PoseStack poseStack, RenderType renderType, List<BlockStateModelPart> parts, int[] tintLayers, int light, int overlay, int outlineColor) {
   }

   @Override
   public void submitBreakingBlockModel(PoseStack poseStack, List<BlockStateModelPart> parts, int progress, boolean translucent) {
   }

   @Override
   public void submitShapeOutline(PoseStack poseStack, VoxelShape shape, RenderType renderType, int color, float width, boolean afterTerrain) {
   }

   @Override
   public void submitItem(PoseStack poseStack, ItemDisplayContext context, int light, int overlay, int outlineColor, int[] tintLayers, ItemQuads quads, ItemStackRenderState.FoilType foil) {
   }

   @Override
   public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
   }

   @Override
   public void submitQuadParticleGroup(QuadParticleRenderState particles) {
   }

   @Override
   public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group group, CameraRenderState camera, boolean onTop) {
   }
}
