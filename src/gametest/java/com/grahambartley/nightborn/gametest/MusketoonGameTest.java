package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.config.MusketoonSettings;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.gun.GunState;
import com.grahambartley.nightborn.gun.Gunfire;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.server.ServerConfigService;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class MusketoonGameTest implements FabricGameTest {

  static final String ARENA = VampireMobGameTest.ARENA;
  static final String YARD = VillageSuspicionGameTest.YARD;
  static final String STRAIGHT_BATCH = "musketoon-straight";
  static final int START = TestPlayers.READY;

  @BeforeBatch(batchId = STRAIGHT_BATCH)
  public void flyStraight(final ServerWorld world) {
    cone(world, 0, 0);
  }

  @AfterBatch(batchId = STRAIGHT_BATCH)
  public void spreadAgain(final ServerWorld world) {
    cone(
        world,
        MusketoonSettings.CONE.defaultValue(),
        MusketoonSettings.CROWDED_CONE.defaultValue());
  }

  private static void cone(final ServerWorld world, final int cone, final int crowded) {
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current()
            .with(MusketoonSettings.CONE, cone)
            .with(MusketoonSettings.CROWDED_CONE, crowded)
            .with(MusketoonSettings.KNOCKBACK_HUNDREDTHS, 0));
  }

  private static ItemStack loaded(final Item round) {
    final ItemStack gun = new ItemStack(GunItems.MUSKETOON);
    GunComponents.set(
        gun,
        GunState.EMPTY
            .filled(GunItem.profile(gun).orElseThrow().shotsPerPowder())
            .primed()
            .seated(new ItemStack(round))
            .rammed());
    return gun;
  }

  private static float fire(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Item round,
      final LivingEntity target) {
    final float before = target.getHealth();
    final ItemStack gun = loaded(round);
    shooter.setStackInHand(Hand.MAIN_HAND, gun);
    context.assertEquals(
        Gunfire.Outcome.FIRED,
        Gunfire.fire(context.getWorld(), shooter, Hand.MAIN_HAND, gun, 0.0F, target),
        "a clean loaded musketoon fires");
    return before - target.getHealth();
  }

  private static IronGolemEntity golem(final TestContext context, final BlockPos relative) {
    final IronGolemEntity golem = context.spawnEntity(EntityType.IRON_GOLEM, relative);
    golem.setAiDisabled(true);
    return golem;
  }

  @GameTest(templateName = YARD, batchId = STRAIGHT_BATCH, tickLimit = START + 10)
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

  @GameTest(templateName = ARENA, batchId = STRAIGHT_BATCH, tickLimit = START + 10)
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
}
