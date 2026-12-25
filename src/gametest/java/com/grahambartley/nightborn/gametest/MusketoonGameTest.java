package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.trap.Grounding;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class MusketoonGameTest implements FabricGameTest {

  static final String ARENA = VampireMobGameTest.ARENA;
  static final String YARD = VillageSuspicionGameTest.YARD;
  static final String RANGE_BATCH = "musketoon-range";
  static final String SILVER_BATCH = "musketoon-silver";
  static final String GROUND_BATCH = "musketoon-ground";
  static final int START = TestPlayers.READY;

  private static float fire(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Item round,
      final LivingEntity target) {
    final float before = target.getHealth();
    SteadyGuns.fire(context, shooter, GunItems.MUSKETOON, round, target);
    return before - target.getHealth();
  }

  private static IronGolemEntity golem(final TestContext context, final BlockPos relative) {
    final IronGolemEntity golem = context.spawnEntity(EntityType.IRON_GOLEM, relative);
    golem.setAiDisabled(true);
    return golem;
  }

  @GameTest(templateName = YARD, batchId = RANGE_BATCH, tickLimit = START + 10)
  public void tenPelletsLandAsOneBlowThatFallsAwayWithRange(final TestContext context) {
    final ServerPlayerEntity shooter = TestPlayers.hunter(context, new BlockPos(0, 2, 0));
    final IronGolemEntity near = golem(context, new BlockPos(2, 2, 0));
    final IronGolemEntity mid = golem(context, new BlockPos(2, 2, 6));
    final IronGolemEntity far = golem(context, new BlockPos(8, 2, 6));
    context.runAtTick(
        START,
        () -> {
          final float atTwo = fire(context, shooter, GunItems.IRON_SHOT, near);
          final float atSix = fire(context, shooter, GunItems.IRON_SHOT, mid);
          final float atTen = fire(context, shooter, GunItems.IRON_SHOT, far);
          context.assertEquals(20.0F, atTwo, "all ten pellets land as one blow of 20 at 2 blocks");
          context.assertTrue(
              atSix < atTwo && atSix > 4.0F, "a shot at 6 blocks has fallen off: " + atSix);
          context.assertTrue(
              atTen < atSix && atTen > 0.0F, "a shot at 10 blocks barely hurts: " + atTen);
          TestPlayers.finish(context, shooter);
        });
  }

  @GameTest(templateName = ARENA, batchId = SILVER_BATCH, tickLimit = START + 10)
  public void silverShotAddsSilverOnceToTheBlow(final TestContext context) {
    final ServerPlayerEntity shooter = TestPlayers.hunter(context, new BlockPos(3, 2, 1));
    final VampireEntity ironStruck = VampireMobGameTest.still(context, new BlockPos(1, 2, 3));
    final VampireEntity silverStruck = VampireMobGameTest.still(context, new BlockPos(5, 2, 3));
    context.runAtTick(
        START,
        () -> {
          final float iron = fire(context, shooter, GunItems.IRON_SHOT, ironStruck);
          final float silver = fire(context, shooter, GunItems.SILVER_SHOT, silverStruck);
          final int bonus = ServerConfigService.current().gear().silverDamage();
          context.assertTrue(iron > 0.0F, "iron shot hurts, lost " + iron);
          context.assertTrue(silver > iron, "silver bites deeper: " + silver + " against " + iron);
          context.assertTrue(
              silver - iron <= bonus + 0.01F,
              "silver adds its bonus once, not per pellet: " + (silver - iron));
          TestPlayers.finish(context, shooter);
        });
  }

  @GameTest(templateName = ARENA, batchId = GROUND_BATCH, tickLimit = START + 10)
  public void aVolleyBringsAVampireDownFromTheAir(final TestContext context) {
    final ServerPlayerEntity shooter = TestPlayers.hunter(context, new BlockPos(3, 2, 1));
    final VampireEntity flying = VampireMobGameTest.still(context, new BlockPos(3, 2, 4));
    context.runAtTick(
        START,
        () -> {
          context.assertTrue(Levitation.start(flying), "the vampire levitates");
          fire(context, shooter, GunItems.IRON_SHOT, flying);
          context.assertTrue(Grounding.on(flying), "a volley grounds a levitating vampire");
          context.assertFalse(Levitation.isLevitating(flying), "the vampire no longer levitates");
          TestPlayers.finish(context, shooter);
        });
  }
}
