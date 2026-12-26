package dev.leo.sableplayerragdoll.neoforge.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import dev.leo.sableplayerragdoll.client.render.MaskedSubmitNodeCollector;

/** The vanilla player renderers, and the pieces that player ragdolls share when they draw with them. */
public final class RagdollPlayerRenderers {
   private static EntityRendererProvider.@Nullable Context context;

   private RagdollPlayerRenderers() {
   }

   public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
      context = event.getContext();
   }

   static EntityRendererProvider.@Nullable Context context() {
      return context;
   }

   @SuppressWarnings("unchecked")
   @Nullable
   public static AvatarRenderer<AbstractClientPlayer> get(PlayerModelType modelType) {
      return (AvatarRenderer<AbstractClientPlayer>) Minecraft.getInstance().getEntityRenderDispatcher().getPlayerRenderers().get(modelType);
   }

   static PlayerSkin skin(GameProfile profile) {
      return Minecraft.getInstance().getSkinManager().createLookup(profile, false).get();
   }

   static ModelPart part(HumanoidModel<?> model, BodyPart bodyPart) {
      return switch (bodyPart) {
         case HEAD -> model.head;
         case TORSO -> model.body;
         case LEFT_ARM -> model.leftArm;
         case RIGHT_ARM -> model.rightArm;
         case LEFT_LEG -> model.leftLeg;
         case RIGHT_LEG -> model.rightLeg;
      };
   }

   static void showOnly(HumanoidModel<?> model, BodyPart bodyPart) {
      for (BodyPart other : BodyPart.values()) {
         part(model, other).visible = other == bodyPart;
      }
   }

   /**
    * Shows one limb of the player model and of armor. Models with another shape, such as wings and capes, go with the torso
    * unless the layer they come from belongs to another limb.
    */
   record PlayerLimbMask(BodyPart bodyPart, boolean drawOtherModels) implements MaskedSubmitNodeCollector.ModelMask {
      @Override
      public boolean draws(Model<?> model) {
         return isBody(model) || this.drawOtherModels;
      }

      @Override
      public void apply(Model<?> model) {
         if (isBody(model)) {
            model.resetPose();
            showOnly((HumanoidModel<?>) model, this.bodyPart);
         }
      }

      private static boolean isBody(Model<?> model) {
         return model instanceof HumanoidModel<?> && !(model instanceof PlayerCapeModel);
      }
   }
}
