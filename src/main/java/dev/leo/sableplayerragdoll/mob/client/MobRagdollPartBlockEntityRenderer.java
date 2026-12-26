package dev.leo.sableplayerragdoll.mob.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import dev.leo.sableplayerragdoll.client.render.EntityModelProbe;
import dev.leo.sableplayerragdoll.client.render.MaskedSubmitNodeCollector;
import dev.leo.sableplayerragdoll.mob.block.MobPartRole;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.mob.client.MobRagdollModelParts.NamedModelPart;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class MobRagdollPartBlockEntityRenderer implements BlockEntityRenderer<MobRagdollPartBlockEntity, MobRagdollPartRenderState> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<Identifier> UNLOADABLE_ENTITY_TYPES = ConcurrentHashMap.newKeySet();
    private static final Set<Identifier> UNRENDERABLE_ENTITY_TYPES = ConcurrentHashMap.newKeySet();

    // Render states ask for an ID, which only entities in a level get
    private static final int UNSPAWNED_ENTITY_ID = -1;

    private final Map<MobRagdollPartBlockEntity, FallbackEntity> fallbackEntities = new WeakHashMap<>();

    public MobRagdollPartBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public MobRagdollPartRenderState createRenderState() {
        return new MobRagdollPartRenderState();
    }

    @Override
    public void extractRenderState(
            MobRagdollPartBlockEntity blockEntity,
            MobRagdollPartRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.anchor = blockEntity.renderAnchor();
        state.texture = blockEntity.texture();
        state.quads = blockEntity.quads();
        state.role = blockEntity.role();
        state.scale = visualFitScale(blockEntity.renderScale());
        state.xSize = blockEntity.xSize();
        state.ySize = blockEntity.ySize();
        state.zSize = blockEntity.zSize();
        state.rotation.set(inverseOrIdentity(new Quaternionf(
                blockEntity.renderQx(), blockEntity.renderQy(), blockEntity.renderQz(), blockEntity.renderQw())));
        Set<String> keepNames = new HashSet<>(blockEntity.keepPartNames());
        keepNames.add(blockEntity.partName());
        state.keepNames = keepNames;
        state.entityRenderer = null;
        state.entityState = null;
        if (state.anchor) {
            this.extractEntity(blockEntity, state, partialTicks);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void extractEntity(MobRagdollPartBlockEntity blockEntity, MobRagdollPartRenderState state, float partialTicks) {
        Identifier entityTypeId = blockEntity.entityType();
        ClientLevel level = Minecraft.getInstance().level;
        if (entityTypeId == null || level == null || blockEntity.partName().isBlank() || state.quads.isEmpty()
                || UNRENDERABLE_ENTITY_TYPES.contains(entityTypeId)) {
            return;
        }

        try {
            LivingEntity entity = liveSourceEntity(blockEntity, level);
            if (entity == null) {
                entity = this.fallbackEntity(blockEntity, level, entityTypeId);
            }
            if (entity == null
                    || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity) instanceof LivingEntityRenderer renderer)) {
                return;
            }

            LivingEntityRenderState entityState = (LivingEntityRenderState) renderer.createRenderState(entity, partialTicks);
            entityState.lightCoords = state.lightCoords;
            entityState.isInvisible = false;
            entityState.isInvisibleToPlayer = false;
            entityState.isBaby = blockEntity.baby();
            entityState.ageInTicks = 0.0F;
            entityState.walkAnimationPos = 0.0F;
            entityState.walkAnimationSpeed = 0.0F;
            entityState.yRot = 0.0F;
            entityState.xRot = 0.0F;
            entityState.outlineColor = 0;
            if (entityState instanceof ArmedEntityRenderState armedState) {
                HumanoidArm arm = armForPart(blockEntity);
                if (arm != HumanoidArm.LEFT) armedState.leftHandItemState.clear();
                if (arm != HumanoidArm.RIGHT) armedState.rightHandItemState.clear();
            }
            state.entityRenderer = renderer;
            state.entityState = entityState;
        } catch (RuntimeException error) {
            reportUnrenderable(entityTypeId, error);
        }
    }

    @Override
    public void submit(MobRagdollPartRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.anchor || this.submitEntityPart(state, poseStack, collector, camera)) {
            return;
        }
        if (state.quads.isEmpty()) {
            MobRagdollQuadRenderer.submitPlaceholder(state, poseStack, collector);
        } else {
            MobRagdollQuadRenderer.submit(state, poseStack, collector);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean submitEntityPart(MobRagdollPartRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.entityRenderer == null || state.entityState == null) {
            return false;
        }

        LivingEntityRenderer renderer = state.entityRenderer;
        LivingEntityRenderState entityState = state.entityState;
        poseStack.pushPose();
        try {
            EntityModelProbe.Result probe = EntityModelProbe.probe(renderer, entityState, camera);
            if (probe == null) {
                return false;
            }

            MobRagdollQuadRenderer.Bounds bounds = MobRagdollQuadRenderer.bounds(state.quads);
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.scale(-state.scale, -state.scale, state.scale);
            poseStack.rotate(state.rotation);
            poseStack.translate(-bounds.centerX() / 16.0F, -bounds.centerY() / 16.0F, -bounds.centerZ() / 16.0F);

            LimbMask mask = new LimbMask(state.keepNames, state.role == MobPartRole.TORSO);
            EntityModel model = probe.model();
            new MaskedSubmitNodeCollector(collector, mask, false).submitModel(
                    model, entityState, poseStack, model.renderType(state.texture),
                    state.lightCoords, probe.overlay(), probe.tint(), null, 0);

            // Layers place held items with the pose that the model has right now
            model.setupAnim(entityState);
            model.resetPose();
            for (RenderLayer layer : (java.util.List<RenderLayer>) renderer.layers) {
                boolean looseGeometry = looseGeometryRole(layer) == state.role;
                layer.submit(poseStack, new MaskedSubmitNodeCollector(collector, new LimbMask(state.keepNames, looseGeometry), looseGeometry),
                        state.lightCoords, entityState, 0.0F, 0.0F);
            }
            return true;
        } catch (RuntimeException error) {
            reportUnrenderable(BuiltInRegistries.ENTITY_TYPE.getKey(entityState.entityType), error);
            return false;
        } finally {
            poseStack.popPose();
        }
    }

    private static void reportUnrenderable(Identifier entityTypeId, RuntimeException error) {
        if (UNRENDERABLE_ENTITY_TYPES.add(entityTypeId)) {
            LOGGER.warn("Failed to draw ragdoll parts of {} with its own renderer; drawing the plain model instead.", entityTypeId, error);
        }
    }

    /** The limb that items and blocks drawn by a layer belong to. */
    private static MobPartRole looseGeometryRole(RenderLayer<?, ?> layer) {
        String name = layer.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        if (name.contains("head")) return MobPartRole.HEAD;
        if (name.contains("hand") || name.contains("arm") && !name.contains("armor")) return MobPartRole.ARM;
        if (name.contains("leg")) return MobPartRole.LEG;
        return MobPartRole.TORSO;
    }

    @Nullable
    private static HumanoidArm armForPart(MobRagdollPartBlockEntity blockEntity) {
        if (blockEntity.role() != MobPartRole.ARM) {
            return null;
        }
        String name = blockEntity.partName().toLowerCase(Locale.ROOT);
        if (name.contains("left")) return HumanoidArm.LEFT;
        return name.contains("right") ? HumanoidArm.RIGHT : null;
    }

    @Nullable
    private static LivingEntity liveSourceEntity(MobRagdollPartBlockEntity blockEntity, ClientLevel level) {
        if (blockEntity.sourceEntityNetworkId() < 0) {
            return null;
        }
        Entity entity = level.getEntity(blockEntity.sourceEntityNetworkId());
        if (entity instanceof LivingEntity living && living.isAlive()
                && BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).equals(blockEntity.entityType())) {
            return living;
        }
        return null;
    }

    @Nullable
    private LivingEntity fallbackEntity(MobRagdollPartBlockEntity blockEntity, ClientLevel level, Identifier entityTypeId) {
        CompoundTag variantData = blockEntity.variantData();
        FallbackEntity cached = this.fallbackEntities.get(blockEntity);
        if (cached == null || cached.variantData() != variantData || cached.entity() == null
                || cached.entity().level() != level || !entityTypeId.equals(BuiltInRegistries.ENTITY_TYPE.getKey(cached.entity().getType()))) {
            cached = new FallbackEntity(variantData, createFallbackEntity(variantData, level, entityTypeId));
            this.fallbackEntities.put(blockEntity, cached);
        }
        return cached.entity();
    }

    @Nullable
    private static LivingEntity createFallbackEntity(@Nullable CompoundTag variantData, ClientLevel level, Identifier entityTypeId) {
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityTypeId).orElse(null);
        if (entityType == null || !(entityType.create(level, EntitySpawnReason.LOAD) instanceof LivingEntity entity)) {
            return null;
        }
        entity.setId(UNSPAWNED_ENTITY_ID);
        if (variantData == null || UNLOADABLE_ENTITY_TYPES.contains(entityTypeId)) {
            return entity;
        }
        try {
            entity.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), variantData));
            entity.setPos(Vec3.ZERO);
            entity.setYRot(0.0F);
            entity.setXRot(0.0F);
            return entity;
        } catch (RuntimeException error) {
            UNLOADABLE_ENTITY_TYPES.add(entityTypeId);
            LOGGER.warn("Failed to apply ragdoll variant data for entity type {}; rendering with default appearance.", entityTypeId, error);
            return createFallbackEntity(null, level, entityTypeId);
        }
    }

    private static float visualFitScale(float scale) {
        return Float.isFinite(scale) && scale > 0.0F ? Math.clamp(scale, 0.05F, 4.0F) : 1.0F;
    }

    private static Quaternionf inverseOrIdentity(Quaternionf rotation) {
        return rotation.isFinite() && rotation.lengthSquared() >= 1.0E-6F ? rotation.normalize().invert() : new Quaternionf();
    }

    private record FallbackEntity(@Nullable CompoundTag variantData, @Nullable LivingEntity entity) {
    }

    /** Shows the parts that belong to this limb, in the pose that the ragdoll was built from. */
    private record LimbMask(Set<String> keepNames, boolean drawUnnamed) implements MaskedSubmitNodeCollector.ModelMask {
        @Override
        public boolean draws(Model<?> model) {
            return model.allParts().size() == 1 ? this.drawUnnamed : MobRagdollModelParts.matchesAny(model, this.keepNames);
        }

        @Override
        public void apply(Model<?> model) {
            if (model.allParts().size() == 1) {
                return;
            }
            model.resetPose();
            for (NamedModelPart part : MobRagdollModelParts.collectNamedParts(model)) {
                if (!MobRagdollModelParts.matchesKeepNames(part.name(), this.keepNames)) {
                    part.part().skipDraw = true;
                }
            }
        }
    }
}
