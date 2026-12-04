package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.ammo.AmmoEntities;
import com.grahambartley.nightborn.ammo.BoltEntity;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class ShotSweepGameTest implements FabricGameTest {

  private static final String ARENA = "nightborn:vampire_arena";

  @GameTest(templateName = ARENA, batchId = "balance-shots", tickLimit = 10)
  public void aRoundClearsEveryShotItsFightersFiredAndNoOther(final TestContext context) {
    final HunterEntity fought = hunter(context, new BlockPos(1, 2, 1));
    final HunterEntity elsewhere = hunter(context, new BlockPos(7, 2, 7));
    final BoltEntity fired = bolt(context, fought, new BlockPos(4, 3, 4));
    final BoltEntity other = bolt(context, elsewhere, new BlockPos(5, 3, 5));
    final BoltEntity ownerless = bolt(context, null, new BlockPos(3, 3, 3));
    final List<Entity> here =
        context.getWorld().getEntitiesByClass(Entity.class, context.getTestBox(), e -> true);
    context.assertEquals(
        ShotSweep.outliving(
                context.getWorld(), here, Set.of(fought.getUuid(), elsewhere.getUuid()), 0)
            .count(),
        1,
        "only the ownerless bolt outlives every round");
    ShotSweep.sweep(here, Set.of(fought.getUuid()));
    context.assertTrue(fired.isRemoved(), "the round's own bolt is gone");
    context.assertFalse(other.isRemoved(), "another round's bolt stays");
    context.assertFalse(ownerless.isRemoved(), "a bolt nobody fired is not the round's to clear");
    context.complete();
  }

  private static HunterEntity hunter(final TestContext context, final BlockPos pos) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, pos);
    hunter.setAiDisabled(true);
    return hunter;
  }

  private static BoltEntity bolt(
      final TestContext context, final Entity owner, final BlockPos pos) {
    final BoltEntity bolt = context.spawnEntity(AmmoEntities.BOLT, pos);
    bolt.setNoGravity(true);
    bolt.setOwner(owner);
    return bolt;
  }
}
