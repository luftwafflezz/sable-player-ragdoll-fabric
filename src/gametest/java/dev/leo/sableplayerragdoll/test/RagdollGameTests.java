package dev.leo.sableplayerragdoll.test;

import dev.leo.sableplayerragdoll.api.PlayerlessRagdollSession;
import dev.leo.sableplayerragdoll.api.RagdollAPI;
import dev.leo.sableplayerragdoll.api.RagdollLaunchOptions;
import dev.leo.sableplayerragdoll.api.RagdollLimbOptions;
import dev.leo.sableplayerragdoll.api.RagdollPoseSnapshot;
import dev.leo.sableplayerragdoll.api.RagdollSession;
import dev.leo.sableplayerragdoll.api.RagdollStartEvent;
import dev.leo.sableplayerragdoll.entity.RagdollSeatEntity;
import dev.leo.sableplayerragdoll.physics.RagdollAssemblyHelper;
import dev.leo.sableplayerragdoll.physics.RagdollPersistentData;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class RagdollGameTests implements FabricGameTest {
   private static final int CHUNK_LOAD_TICKS = 20;
   private static final int FLOOR_Y = 100;

   private static UUID cancelFor;

   static {
      RagdollStartEvent.EVENT.register(event -> {
         if (event.player().getUUID().equals(cancelFor)) event.setCanceled(true);
      });
   }

   @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 300)
   public void dummyRagdollSpawnsAndLands(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      Vec3 floor = floorNearSpawn(level, 0);
      UUID[] root = new UUID[1];
      double[] startY = new double[1];
      helper.runAfterDelay(CHUNK_LOAD_TICKS, () -> {
         PlayerlessRagdollSession session = RagdollAPI.spawnPlayerless(level, floor.add(0, 5, 0), 0.0);
         helper.assertTrue(session != null, "ragdoll did not spawn");
         root[0] = session.id();
         int parts = RagdollAssemblyHelper.linkedParts(level, root[0]).size();
         helper.assertTrue(parts == 6, "expected 6 body parts, got " + parts);
         startY[0] = torsoY(level, root[0]);
      });
      helper.runAfterDelay(CHUNK_LOAD_TICKS + 80, () -> {
         double y = torsoY(level, root[0]);
         helper.assertTrue(y < startY[0] - 1.0, "ragdoll did not fall: " + startY[0] + " -> " + y);
         helper.assertTrue(y > floor.y, "ragdoll fell through the floor at " + floor.y + ": " + y);
         helper.assertTrue(RagdollAssemblyHelper.linkedParts(level, root[0]).size() == 6, "ragdoll lost body parts");
         helper.assertTrue(RagdollAPI.remove(level, root[0]), "ragdoll was not removed");
         helper.succeed();
      });
   }

   @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 300)
   public void playerIsSeatedAndCannotDismountEarly(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      Vec3 floor = floorNearSpawn(level, 64);
      ServerPlayer player = player(helper, floor);
      helper.runAfterDelay(CHUNK_LOAD_TICKS, () ->
         helper.assertTrue(launch(player) != null, "player did not ragdoll"));
      helper.runAfterDelay(CHUNK_LOAD_TICKS + 20, () -> {
         helper.assertTrue(player.getVehicle() instanceof RagdollSeatEntity, "player is not seated in the ragdoll");
         player.stopRiding();
         helper.assertTrue(player.getVehicle() instanceof RagdollSeatEntity, "player left before the minimum time");
      });
      helper.runAfterDelay(CHUNK_LOAD_TICKS + 90, player::stopRiding);
      helper.runAfterDelay(CHUNK_LOAD_TICKS + 100, () -> {
         helper.assertFalse(RagdollAPI.isRagdolled(player), "player is still ragdolled after getting up");
         helper.assertFalse(player.getVehicle() instanceof RagdollSeatEntity, "player is still seated");
         helper.assertTrue(player.getY() > floor.y - 1.0, "player ended up below the floor: " + player.getY());
         player.server.getPlayerList().remove(player);
         helper.succeed();
      });
   }

   @GameTest(template = EMPTY_STRUCTURE)
   public void startEventCanBeCanceled(GameTestHelper helper) {
      ServerPlayer player = player(helper, helper.absoluteVec(new Vec3(4, 2, 4)));
      cancelFor = player.getUUID();
      helper.assertTrue(launch(player) == null, "canceled launch still ragdolled the player");
      player.server.getPlayerList().remove(player);
      helper.succeed();
   }

   @GameTest(template = EMPTY_STRUCTURE)
   public void entityDataIsSaved(GameTestHelper helper) {
      Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 1));
      RagdollPersistentData.get(pig).putString("Test", "kept");
      CompoundTag saved = pig.saveWithoutId(new CompoundTag());
      Pig copy = EntityType.PIG.create(helper.getLevel());
      copy.load(saved);
      helper.assertTrue("kept".equals(RagdollPersistentData.get(copy).getString("Test")), "data was lost: " + saved);
      helper.succeed();
   }

   /**
    * Builds a stone floor near the world origin and returns the middle of its top. The game test server puts tests
    * millions of blocks away, where the physics engine is too imprecise for a ragdoll to land on anything.
    */
   private static Vec3 floorNearSpawn(ServerLevel level, int x) {
      BlockPos center = new BlockPos(x + 8, FLOOR_Y, 8);
      for (int cx = -1; cx <= 1; cx++) {
         for (int cz = -1; cz <= 1; cz++) {
            level.setChunkForced((x >> 4) + cx, cz, true);
         }
      }
      for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, 0, -8), center.offset(8, 0, 8))) {
         level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
      }
      return new Vec3(center.getX() + 0.5, FLOOR_Y + 1, center.getZ() + 0.5);
   }

   private static ServerPlayer player(GameTestHelper helper, Vec3 pos) {
      ServerPlayer player = helper.makeMockServerPlayerInLevel();
      player.teleportTo(pos.x, pos.y, pos.z);
      return player;
   }

   /** Passes a pose because without one the launch waits for the client to send its own. */
   private static RagdollSession launch(ServerPlayer player) {
      return RagdollAPI.launch(player, new Vec3(0, 4, 0), RagdollLaunchOptions.defaults(),
         new RagdollPoseSnapshot(RagdollLimbOptions.defaults(), player.yBodyRot));
   }

   private static double torsoY(ServerLevel level, UUID root) {
      SubLevel torso = SubLevelContainer.getContainer(level).getSubLevel(root);
      return torso == null ? Double.NaN : torso.logicalPose().position().y();
   }
}
