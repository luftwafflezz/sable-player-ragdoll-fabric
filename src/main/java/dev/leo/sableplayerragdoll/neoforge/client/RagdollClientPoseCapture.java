package dev.leo.sableplayerragdoll.neoforge.client;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import dev.leo.sableplayerragdoll.api.RagdollLimbConfig;
import dev.leo.sableplayerragdoll.api.RagdollLimbOptions;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import dev.leo.sableplayerragdoll.mob.client.EmfVanillaModelCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

public final class RagdollClientPoseCapture {

   private RagdollClientPoseCapture() {
   }

   public static RagdollLimbOptions capture() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!(minecraft.player instanceof AbstractClientPlayer player)) {
         return RagdollLimbOptions.defaults();
      }

      AvatarRenderer<AbstractClientPlayer> renderer = RagdollPlayerRenderers.get(player.getSkin().model());
      if (renderer == null) {
         return RagdollLimbOptions.defaults();
      }

      AvatarRenderState state = renderer.createRenderState(player, 1.0F);
      state.walkAnimationPos = player.walkAnimation.position(1.0F);
      state.walkAnimationSpeed = Math.min(player.walkAnimation.speed(1.0F), 1.0F);
      PlayerModel model = renderer.getModel();
      try (EmfVanillaModelCompat.Session ignored = EmfVanillaModelCompat.enter(model)) {
         model.setupAnim(state);

         return RagdollLimbOptions.builder()
            .limb(BodyPart.HEAD, pose(model.head))
            .limb(BodyPart.TORSO, pose(model.body))
            .limb(BodyPart.LEFT_ARM, pose(model.leftArm))
            .limb(BodyPart.RIGHT_ARM, pose(model.rightArm))
            .limb(BodyPart.LEFT_LEG, pose(model.leftLeg))
            .limb(BodyPart.RIGHT_LEG, pose(model.rightLeg))
            .build();
      }
   }

   private static RagdollLimbConfig pose(ModelPart part) {
      return RagdollLimbConfig.builder()
         .initialRotation(degrees(part.xRot), -degrees(part.yRot), degrees(part.zRot))
         .build();
   }

   private static double degrees(float radians) {
      return radians * Mth.RAD_TO_DEG;
   }
}
