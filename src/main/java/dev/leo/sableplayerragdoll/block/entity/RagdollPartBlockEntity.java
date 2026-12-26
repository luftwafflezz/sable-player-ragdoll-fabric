package dev.leo.sableplayerragdoll.block.entity;

import com.mojang.serialization.Codec;
import dev.leo.sableplayerragdoll.physics.RagdollSkinProfiles;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.UUIDUtil;
import dev.leo.sableplayerragdoll.physics.RagdollBlockIdentity;
import dev.leo.sableplayerragdoll.physics.RagdollBlockOwnership;
import dev.leo.sableplayerragdoll.physics.RagdollOwnedBlock;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.leo.sableplayerragdoll.RagdollGrabCallbacks;
import dev.leo.sableplayerragdoll.physics.RagdollAssemblyHelper;
import dev.leo.sableplayerragdoll.physics.RagdollControlHelper;
import dev.leo.sableplayerragdoll.physics.RagdollRegistry;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.physics.constraint.ConstraintJointAxis;
import dev.ryanhcode.sable.api.physics.constraint.PhysicsConstraintHandle;
import dev.leo.sableplayerragdoll.physics.SableConstraintCompat;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class RagdollPartBlockEntity extends BlockEntity implements BlockEntitySubLevelActor, RagdollOwnedBlock {
    private static final MapCodec<CompoundTag> TAG_CODEC = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);
   private final RagdollBlockIdentity ragdollIdentity = new RagdollBlockIdentity();

    @Override
    public RagdollBlockIdentity ragdollIdentity() { return ragdollIdentity; }

    @Override
    public void setRagdollIdentity(UUID owner, UUID limb, String kind) {
        ragdollIdentity.assign(owner, limb, kind);
        setChanged();
    }

    @Override
    public void markSevered() {
        ragdollIdentity.sever(level == null ? 0 : level.getGameTime());
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

   private static final double GRAB_STIFFNESS = 500.0;
   private static final double GRAB_DAMPING = 50.0;
   private static final double GRAB_MAX_FORCE = 200.0;
   private static final double GRAB_HOLD_DISTANCE = 1.0;
   private static final double GRAB_ANCHOR_Y_OFFSET = -0.6;
   private static final double GRAB_MAX_DISTANCE = 4.0;
   private BodyPart bodyPart = BodyPart.TORSO;
   @Nullable
   private UUID skinUuid;
   private String skinName = "Player";
   private String skinTextures = "";
   private String skinTexturesSignature = "";
   private ItemStack mainHandItem = ItemStack.EMPTY;
   private ItemStack offHandItem = ItemStack.EMPTY;
   private ItemStack headItem = ItemStack.EMPTY;
   private ItemStack chestItem = ItemStack.EMPTY;
   private ItemStack legsItem = ItemStack.EMPTY;
   private ItemStack feetItem = ItemStack.EMPTY;
   private float maxHealth = 20f;
   private boolean corpse;
   private Map<String, List<ItemStack>> curiosItems = new LinkedHashMap<>();
   private Map<String, List<ItemStack>> curiosCosmeticItems = new LinkedHashMap<>();
   private Map<String, List<Boolean>> curiosRenderOptions = new LinkedHashMap<>();
   private Map<String, List<ItemStack>> accessoriesItems = new LinkedHashMap<>();
   private Map<String, List<ItemStack>> accessoriesCosmeticItems = new LinkedHashMap<>();
   private Map<String, List<Boolean>> accessoriesRenderOptions = new LinkedHashMap<>();
   private final Map<UUID, GrabConstraint> grabbers = new HashMap<>();

   public RagdollPartBlockEntity(BlockPos pos, BlockState state) {
      super(RagdollPartBlockEntities.ragdollPart(), pos, state);
   }

   public void configure(BodyPart bodyPart, GameProfile profile) {
      this.bodyPart = bodyPart;
      this.skinUuid = profile.id();
      this.skinName = profile.name() == null || profile.name().isBlank() ? "Player" : profile.name();
      Property textures = profile.properties().get("textures").stream().findFirst().orElse(null);
      this.skinTextures = textures == null ? "" : textures.value();
      this.skinTexturesSignature = textures == null || textures.signature() == null ? "" : textures.signature();
      this.setChanged();
   }

   public void configure(BodyPart bodyPart, Player player) {
      this.configure(bodyPart, player.getGameProfile());
      this.maxHealth = (float) player.getMaxHealth();
      this.mainHandItem = player.getItemBySlot(EquipmentSlot.MAINHAND).copy();
      this.offHandItem = player.getItemBySlot(EquipmentSlot.OFFHAND).copy();
      this.headItem = player.getItemBySlot(EquipmentSlot.HEAD).copy();
      this.chestItem = player.getItemBySlot(EquipmentSlot.CHEST).copy();
      this.legsItem = player.getItemBySlot(EquipmentSlot.LEGS).copy();
      this.feetItem = player.getItemBySlot(EquipmentSlot.FEET).copy();
      this.setChanged();
   }

   public BodyPart bodyPart() {
      return this.bodyPart;
   }

   public float maxHealth() {
      return this.maxHealth;
   }

   public boolean isCorpse() {
      return this.corpse;
   }

   public void setCorpse(boolean corpse) {
      if (this.corpse != corpse) {
         this.corpse = corpse;
         this.setChanged();
      }
   }

   public void startGrab(UUID playerId) {
      this.grabbers.computeIfAbsent(playerId, GrabConstraint::new);
      this.setChanged();
   }

   public void stopGrab(UUID playerId) {
      GrabConstraint constraint = this.grabbers.remove(playerId);
      if (constraint != null) {
         constraint.removeJoint();
         this.setChanged();
      }
   }

   @Override
   public void sable$physicsTick(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
      if (!ragdollIdentity.severed() && this.bodyPart == BodyPart.TORSO && subLevel.getLevel() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
         dev.leo.sableplayerragdoll.physics.RagdollRelationships.withBlock(this, () ->
               RagdollRegistry.tryRestoreOnLoad(serverLevel, subLevel));
      }
      this.checkGrabbers();

      for (GrabConstraint constraint : this.grabbers.values()) {
         constraint.physicsTick(subLevel);
      }

      if (ragdollIdentity.severed()) return;
      dev.leo.sableplayerragdoll.physics.RagdollRelationships.withBlock(this, () -> {
         if (this.bodyPart == BodyPart.TORSO) {
            RagdollControlHelper.apply(subLevel, handle, timeStep);
         } else if (this.bodyPart == BodyPart.LEFT_ARM || this.bodyPart == BodyPart.RIGHT_ARM) {
            RagdollControlHelper.applyArm(subLevel, handle, timeStep, this.bodyPart);
            RagdollControlHelper.applyArmGrab(subLevel, this.bodyPart);
         }
      });
   }

   private void checkGrabbers() {
      if (this.level == null || this.grabbers.isEmpty()) {
         return;
      }

      Vector3d center = this.grabCenter();
      for (Iterator<Map.Entry<UUID, GrabConstraint>> it = this.grabbers.entrySet().iterator(); it.hasNext();) {
         Map.Entry<UUID, GrabConstraint> entry = it.next();
         Player player = this.level.getPlayerByUUID(entry.getKey());
         boolean invalid = player == null || player.isDeadOrDying() || player.isSpectator();
         if (!invalid) {
            double distanceSq = Sable.HELPER.distanceSquaredWithSubLevels(
               this.level, JOMLConversion.toJOML(player.getEyePosition()), center);
            invalid = distanceSq > GRAB_MAX_DISTANCE * GRAB_MAX_DISTANCE;
         }
         if (invalid) {
            entry.getValue().removeJoint();
            it.remove();
            this.notifyReleased(entry.getKey());
            this.setChanged();
         }
      }
   }

   private void removeAllGrabbers() {
      if (!this.grabbers.isEmpty()) {
         for (Map.Entry<UUID, GrabConstraint> entry : this.grabbers.entrySet()) {
            entry.getValue().removeJoint();
            this.notifyReleased(entry.getKey());
         }
         this.grabbers.clear();
         this.setChanged();
      }
   }

   private void notifyReleased(UUID playerId) {
      if (this.level != null && this.level.getPlayerByUUID(playerId) instanceof ServerPlayer serverPlayer) {
         RagdollGrabCallbacks.notifyReleased(serverPlayer);
      }
   }

   @Override
   public void setRemoved() {
      super.setRemoved();
        dev.leo.sableplayerragdoll.physics.RagdollRelationships.forget(this);
      this.removeAllGrabbers();
   }

   public Vector3d grabCenter() {
      return JOMLConversion.atCenterOf(this.getBlockPos());
   }

   public GameProfile skinProfile() {
      Property textures = this.skinTextures.isBlank() ? null
         : this.skinTexturesSignature.isBlank() ? new Property("textures", this.skinTextures) : new Property("textures", this.skinTextures, this.skinTexturesSignature);
      return RagdollSkinProfiles.create(this.skinUuid != null ? this.skinUuid : UUID.nameUUIDFromBytes(this.skinName.getBytes()), this.skinName, textures);
   }

   public void setItemForSlot(EquipmentSlot slot, ItemStack stack) {
      switch (slot) {
         case MAINHAND -> this.mainHandItem = stack.copy();
         case OFFHAND -> this.offHandItem = stack.copy();
         case HEAD -> this.headItem = stack.copy();
         case CHEST -> this.chestItem = stack.copy();
         case LEGS -> this.legsItem = stack.copy();
         case FEET -> this.feetItem = stack.copy();
         default -> { return; }
      }
      this.setChanged();
   }

   public ItemStack itemBySlot(EquipmentSlot slot) {
      return switch (slot) {
         case MAINHAND -> this.mainHandItem;
         case OFFHAND -> this.offHandItem;
         case HEAD -> this.headItem;
         case CHEST -> this.chestItem;
         case LEGS -> this.legsItem;
         case FEET -> this.feetItem;
         default -> ItemStack.EMPTY;
      };
   }

   public void setCurioItems(String slotId, List<ItemStack> stacks) {
      if (stacks == null || stacks.stream().allMatch(ItemStack::isEmpty)) {
         this.curiosItems.remove(slotId);
      } else {
         this.curiosItems.put(slotId, Collections.unmodifiableList(new ArrayList<>(stacks)));
      }
      this.setChanged();
   }

   public Map<String, List<ItemStack>> getCurioItems() {
      return Collections.unmodifiableMap(this.curiosItems);
   }

   public void setCurioCosmeticItems(String slotId, List<ItemStack> stacks) {
      if (stacks == null || stacks.stream().allMatch(ItemStack::isEmpty)) {
         this.curiosCosmeticItems.remove(slotId);
      } else {
         this.curiosCosmeticItems.put(slotId, Collections.unmodifiableList(new ArrayList<>(stacks)));
      }
      this.setChanged();
   }

   public Map<String, List<ItemStack>> getCurioCosmeticItems() {
      return Collections.unmodifiableMap(this.curiosCosmeticItems);
   }

   public void setCurioRenderOptions(String slotId, List<Boolean> options) {
      if (options == null || options.isEmpty()) {
         this.curiosRenderOptions.remove(slotId);
      } else {
         this.curiosRenderOptions.put(slotId, List.copyOf(options));
      }
      this.setChanged();
   }

   public Map<String, List<Boolean>> getCurioRenderOptions() {
      return Collections.unmodifiableMap(this.curiosRenderOptions);
   }

   public boolean hasCurioItems() {
      return !this.curiosItems.isEmpty() || !this.curiosCosmeticItems.isEmpty() || !this.curiosRenderOptions.isEmpty();
   }

   public void setAccessoriesItems(String slotName, List<ItemStack> stacks) {
      if (stacks == null || stacks.stream().allMatch(ItemStack::isEmpty)) {
         this.accessoriesItems.remove(slotName);
      } else {
         this.accessoriesItems.put(slotName, Collections.unmodifiableList(new ArrayList<>(stacks)));
      }
      this.setChanged();
   }

   public void setAccessoriesCosmeticItems(String slotName, List<ItemStack> stacks) {
      if (stacks == null || stacks.stream().allMatch(ItemStack::isEmpty)) {
         this.accessoriesCosmeticItems.remove(slotName);
      } else {
         this.accessoriesCosmeticItems.put(slotName, Collections.unmodifiableList(new ArrayList<>(stacks)));
      }
      this.setChanged();
   }

   public void setAccessoriesRenderOptions(String slotName, List<Boolean> options) {
      if (options == null || options.isEmpty()) {
         this.accessoriesRenderOptions.remove(slotName);
      } else {
         this.accessoriesRenderOptions.put(slotName, List.copyOf(options));
      }
      this.setChanged();
   }

   public Map<String, List<ItemStack>> getAccessoriesItems() {
      return Collections.unmodifiableMap(this.accessoriesItems);
   }

   public Map<String, List<ItemStack>> getAccessoriesCosmeticItems() {
      return Collections.unmodifiableMap(this.accessoriesCosmeticItems);
   }

   public Map<String, List<Boolean>> getAccessoriesRenderOptions() {
      return Collections.unmodifiableMap(this.accessoriesRenderOptions);
   }

   public boolean hasAccessoriesItems() {
      return !this.accessoriesItems.isEmpty() || !this.accessoriesCosmeticItems.isEmpty() || !this.accessoriesRenderOptions.isEmpty();
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        ragdollIdentity.save(tag);
      tag.putString("BodyPart", this.bodyPart.name());
      if (this.skinUuid != null) {
         tag.store("SkinUuid", UUIDUtil.CODEC, this.skinUuid);
      }

      tag.putFloat("MaxHealth", this.maxHealth);
      tag.putBoolean("Corpse", this.corpse);
      tag.putString("SkinName", this.skinName);
      tag.putString("SkinTextures", this.skinTextures);
      tag.putString("SkinTexturesSignature", this.skinTexturesSignature);
      if (!this.curiosRenderOptions.isEmpty()) tag.put("CurioRenderOptions", saveBooleanSlotMap(this.curiosRenderOptions));
      if (!this.accessoriesRenderOptions.isEmpty()) tag.put("AccessoriesRenderOptions", saveBooleanSlotMap(this.accessoriesRenderOptions));
      output.store(TAG_CODEC, tag);
      saveItem(output, "MainHandItem", this.mainHandItem);
      saveItem(output, "OffHandItem", this.offHandItem);
      saveItem(output, "HeadItem", this.headItem);
      saveItem(output, "ChestItem", this.chestItem);
      saveItem(output, "LegsItem", this.legsItem);
      saveItem(output, "FeetItem", this.feetItem);
      if (!this.curiosItems.isEmpty()) output.store("CurioItems", SLOT_ITEMS_CODEC, this.curiosItems);
      if (!this.curiosCosmeticItems.isEmpty()) output.store("CurioCosmeticItems", SLOT_ITEMS_CODEC, this.curiosCosmeticItems);
      if (!this.accessoriesItems.isEmpty()) output.store("AccessoriesItems", SLOT_ITEMS_CODEC, this.accessoriesItems);
      if (!this.accessoriesCosmeticItems.isEmpty()) output.store("AccessoriesCosmeticItems", SLOT_ITEMS_CODEC, this.accessoriesCosmeticItems);
      if (!this.accessoriesRenderOptions.isEmpty()) tag.put("AccessoriesRenderOptions", saveBooleanSlotMap(this.accessoriesRenderOptions));
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
        CompoundTag tag = input.read(TAG_CODEC).orElseGet(CompoundTag::new);
        ragdollIdentity.load(tag);
      this.bodyPart = BodyPart.byName(tag.getStringOr("BodyPart", ""));
      this.maxHealth = tag.contains("MaxHealth") ? tag.getFloatOr("MaxHealth", 0.0F) : 20f;
      this.corpse = tag.getBooleanOr("Corpse", false);
      this.skinUuid = tag.read("SkinUuid", UUIDUtil.CODEC).isPresent() ? tag.read("SkinUuid", UUIDUtil.CODEC).orElseThrow() : null;
      this.skinName = tag.getStringOr("SkinName", "").isBlank() ? "Player" : tag.getStringOr("SkinName", "");
      this.skinTextures = tag.getStringOr("SkinTextures", "");
      this.skinTexturesSignature = tag.getStringOr("SkinTexturesSignature", "");
      this.mainHandItem = loadItem(input, "MainHandItem");
      this.offHandItem = loadItem(input, "OffHandItem");
      this.headItem = loadItem(input, "HeadItem");
      this.chestItem = loadItem(input, "ChestItem");
      this.legsItem = loadItem(input, "LegsItem");
      this.feetItem = loadItem(input, "FeetItem");
      loadSlotMap(input, "CurioItems", this.curiosItems);
      loadSlotMap(input, "CurioCosmeticItems", this.curiosCosmeticItems);
      loadBooleanSlotMap(tag, "CurioRenderOptions", this.curiosRenderOptions);
      loadSlotMap(input, "AccessoriesItems", this.accessoriesItems);
      loadSlotMap(input, "AccessoriesCosmeticItems", this.accessoriesCosmeticItems);
      loadBooleanSlotMap(tag, "AccessoriesRenderOptions", this.accessoriesRenderOptions);
   }

   @Override
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
      return this.saveCustomOnly(registries);
   }

   private static final Codec<Map<String, List<ItemStack>>> SLOT_ITEMS_CODEC = Codec.unboundedMap(Codec.STRING, ItemStack.OPTIONAL_CODEC.listOf());

   private static void saveItem(ValueOutput output, String key, ItemStack stack) {
      if (!stack.isEmpty()) {
         output.store(key, ItemStack.CODEC, stack);
      }
   }

   private static ItemStack loadItem(ValueInput input, String key) {
      return input.read(key, ItemStack.CODEC).orElse(ItemStack.EMPTY);
   }

   private static void loadSlotMap(ValueInput input, String key, Map<String, List<ItemStack>> target) {
      target.clear();
      input.read(key, SLOT_ITEMS_CODEC).ifPresent(slots -> slots.forEach((slot, stacks) -> target.put(slot, new ArrayList<>(stacks))));
   }

   private static ListTag saveBooleanSlotMap(Map<String, List<Boolean>> slotMap) {
      ListTag list = new ListTag();
      slotMap.forEach((slotId, options) -> {
         CompoundTag slotTag = new CompoundTag();
         slotTag.putString("SlotId", slotId);
         ListTag optionList = new ListTag();
         for (Boolean option : options) {
            CompoundTag optionTag = new CompoundTag();
            optionTag.putBoolean("Render", Boolean.TRUE.equals(option));
            optionList.add(optionTag);
         }
         slotTag.put("Options", optionList);
         list.add(slotTag);
      });
      return list;
   }

   private static void loadBooleanSlotMap(CompoundTag tag, String key, Map<String, List<Boolean>> out) {
      out.clear();
      if (!tag.contains(key)) return;
      ListTag list = tag.getListOrEmpty(key);
      for (int i = 0; i < list.size(); i++) {
         CompoundTag slotTag = list.getCompoundOrEmpty(i);
         String slotId = slotTag.getStringOr("SlotId", "");
         ListTag optionList = slotTag.getListOrEmpty("Options");
         List<Boolean> options = new ArrayList<>(optionList.size());
         for (int j = 0; j < optionList.size(); j++) {
            options.add(optionList.getCompoundOrEmpty(j).getBooleanOr("Render", false));
         }
         if (!slotId.isBlank()) out.put(slotId, List.copyOf(options));
      }
   }

   private final class GrabConstraint {
      private final UUID playerId;
      @Nullable
      private PhysicsConstraintHandle constraintHandle;

      private GrabConstraint(UUID playerId) {
         this.playerId = playerId;
      }

      private void physicsTick(ServerSubLevel subLevel) {
         this.removeJoint();
         if (RagdollPartBlockEntity.this.level == null) {
            return;
         }

         Player player = RagdollPartBlockEntity.this.level.getPlayerByUUID(this.playerId);
         if (player == null || player.isDeadOrDying() || player.isSpectator()) {
            return;
         }

         SubLevel standingSubLevel = Sable.HELPER.getTrackingSubLevel(player);
         if (standingSubLevel != null && subLevel.getLevel() instanceof ServerLevel level
               && RagdollAssemblyHelper.isRagdollPart(level, standingSubLevel.getUniqueId())) {
            return;
         }

         Vector3d constraintGoal = JOMLConversion.toJOML(player.getEyePosition().add(0, GRAB_ANCHOR_Y_OFFSET, 0).add(player.getLookAngle().scale(GRAB_HOLD_DISTANCE)));
         Vector3d constraintPosition = RagdollPartBlockEntity.this.grabCenter();
         double validRange = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).getValue() + 2.0;
         double currentDistance = Sable.HELPER.distanceSquaredWithSubLevels(RagdollPartBlockEntity.this.level, constraintGoal, constraintPosition);
         if (currentDistance > validRange * validRange) {
            return;
         }

         ServerSubLevelContainer container = SubLevelContainer.getContainer(subLevel.getLevel());
         if (container == null) {
            return;
         }

         SubLevelPhysicsSystem physicsSystem = container.physicsSystem();
         this.constraintHandle = SableConstraintCompat.addConstraint(
            physicsSystem.getPipeline(), null, subLevel,
            SableConstraintCompat.free(constraintGoal, constraintPosition, new Quaterniond()));

         for (ConstraintJointAxis axis : ConstraintJointAxis.LINEAR) {
            this.constraintHandle.setMotor(axis, 0.0, GRAB_STIFFNESS, GRAB_DAMPING, true, GRAB_MAX_FORCE);
         }
      }

      private void removeJoint() {
         if (this.constraintHandle != null) {
            this.constraintHandle.remove();
            this.constraintHandle = null;
         }
      }
   }

   public enum BodyPart implements StringRepresentable {
      HEAD("head"),
      TORSO("torso"),
      LEFT_ARM("left_arm"),
      RIGHT_ARM("right_arm"),
      LEFT_LEG("left_leg"),
      RIGHT_LEG("right_leg");

      private final String serializedName;

      BodyPart(String serializedName) {
         this.serializedName = serializedName;
      }

      public float renderScale() {
         return switch (this) {
            case HEAD, TORSO, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG -> 0.9375F;
         };
      }

      @Override
      public String getSerializedName() {
         return this.serializedName;
      }

      public static BodyPart byName(String name) {
         for (BodyPart part : values()) {
            if (part.name().equals(name) || part.serializedName.equals(name)) {
               return part;
            }
         }

         return TORSO;
      }
   }
}
