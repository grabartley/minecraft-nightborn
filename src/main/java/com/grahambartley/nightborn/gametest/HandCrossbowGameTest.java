package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.config.GearSettings;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.gear.HandShots;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.guild.Sidearm;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.EldestEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.slayer.Charges;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class HandCrossbowGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int RELOAD_LIMIT = 200;
  static final float BOLT = GearSettings.HAND_CROSSBOW_DAMAGE.defaultValue();
  static final int TRUE_BLOCKS = GearSettings.HAND_CROSSBOW_TRUE_BLOCKS.defaultValue();
  static final int RELOAD_TICKS = GearSettings.HAND_CROSSBOW_RELOAD_TICKS.defaultValue() + 20;

  private static ItemStack loaded() {
    return HandCrossbowItem.loadedWith(
        new ItemStack(GearItems.HAND_CROSSBOW), new ItemStack(Items.ARROW));
  }

  private static ServerPlayerEntity shooter(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final Vec3d at = context.getAbsolute(new Vec3d(1.5, 2.0, 1.5));
    player.refreshPositionAndAngles(at.getX(), at.getY(), at.getZ(), 0.0F, 0.0F);
    return player;
  }

  private static <T extends LivingEntity> T still(final T body) {
    if (body instanceof MobEntity mob) {
      mob.setAiDisabled(true);
    }
    return body;
  }

  private static VampireEntity windingUp(final TestContext context, final BlockPos at) {
    final VampireEntity vampire = still(context.spawnEntity(NightbornMobs.VAMPIRE, at));
    vampire.setNoGravity(true);
    return vampire;
  }

  private static void shoot(final ServerPlayerEntity shooter, final LivingEntity victim) {
    final ArrowEntity bolt =
        new ArrowEntity(shooter.getWorld(), shooter, new ItemStack(Items.ARROW), null);
    HandShots.mark(bolt, TRUE_BLOCKS);
    HandShots.landsThroughImmunity(bolt, victim);
    victim.damage(shooter.getDamageSources().arrow(bolt, shooter), BOLT);
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void anOffHandUseFiresPastAKnife(final TestContext context) {
    final ServerPlayerEntity player = shooter(context);
    context.runAtTick(
        START,
        () -> {
          player.setStackInHand(Hand.MAIN_HAND, new ItemStack(GearItems.HUNTING_KNIFE));
          player.setStackInHand(Hand.OFF_HAND, loaded());
          player.interactionManager.interactItem(
              player, player.getServerWorld(), player.getOffHandStack(), Hand.OFF_HAND);
          context.assertFalse(
              HandCrossbowItem.loaded(player.getOffHandStack()), "the off hand has fired");
          context.assertFalse(
              context
                  .getWorld()
                  .getEntitiesByClass(
                      PersistentProjectileEntity.class,
                      context.getTestBox().expand(4.0),
                      HandShots::marked)
                  .isEmpty(),
              "a hand shot is in the air");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aBoltStaggersAVampireMidLeapButNotOneStandingStill(final TestContext context) {
    final ServerPlayerEntity player = shooter(context);
    final VampireEntity leaping = windingUp(context, new BlockPos(2, 4, 4));
    final VampireEntity standing =
        still(context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(5, 2, 4)));
    context.runAtTick(
        START,
        () -> {
          Charges.start(leaping);
          final float before = standing.getHealth();
          shoot(player, leaping);
          shoot(player, standing);
          context.assertTrue(Holds.staggered(leaping), "the leaping vampire is staggered");
          context.assertFalse(Holds.still(standing), "the standing vampire is not held");
          context.assertTrue(
              standing.getHealth() < before, "the standing vampire still takes the bolt");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aBossTakesTheBoltButIsNeverStaggered(final TestContext context) {
    final ServerPlayerEntity player = shooter(context);
    final EldestEntity eldest =
        still(context.spawnEntity(NightbornMobs.ELDEST, new BlockPos(4, 4, 4)));
    eldest.setNoGravity(true);
    context.runAtTick(
        START,
        () -> {
          Charges.start(eldest);
          final float before = eldest.getHealth();
          shoot(player, eldest);
          context.assertFalse(Holds.still(eldest), "a boss is not staggered");
          context.assertTrue(eldest.getHealth() < before, "a boss still takes the bolt");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void twoBoltsInOneTickStaggerOnceAndBothHurt(final TestContext context) {
    final ServerPlayerEntity first = shooter(context);
    final ServerPlayerEntity second = shooter(context);
    final VampireEntity vampire = windingUp(context, new BlockPos(4, 4, 4));
    context.runAtTick(
        START,
        () -> {
          Charges.start(vampire);
          final float before = vampire.getHealth();
          shoot(first, vampire);
          final long until = Holds.state(vampire).until();
          final float afterOne = vampire.getHealth();
          shoot(second, vampire);
          context.assertTrue(afterOne < before, "the first bolt hurts");
          context.assertTrue(vampire.getHealth() < afterOne, "the second bolt hurts too");
          context.assertEquals(
              Holds.state(vampire).until(), until, "the vampire is staggered once");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = RELOAD_LIMIT)
  public void aHunterFiresReloadsAndRunsOut(final TestContext context) {
    final HunterEntity hunter = still(context.spawnEntity(GuildMobs.HUNTER, new BlockPos(1, 2, 1)));
    TestHunters.unskilled(context, hunter);
    final VampireEntity vampire =
        still(context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(6, 2, 6)));
    final Sidearm sidearm = new Sidearm();
    context.runAtTick(
        START,
        () -> {
          hunter.arm("nightborn:slayer");
          hunter.equipStack(
              EquipmentSlot.OFFHAND, sidearm.stack(hunter, hunter.carriedKit().bolt()));
          context.assertEquals(hunter.belt().bolts(), 7, "one of eight bolts sits loaded");
          context.assertTrue(Sidearm.fire(hunter, vampire, 0.0F), "the hunter fires");
          context.assertFalse(hunter.belt().loaded(), "the hand crossbow is spent");
        });
    context.runAtTick(
        START + 1,
        () -> {
          sidearm.tick(hunter, hunter.carriedKit().bolt(), vampire);
          context.assertTrue(HandCrossbowItem.reloading(hunter), "the hunter reloads");
        });
    context.runAtTick(
        START + RELOAD_TICKS,
        () -> {
          sidearm.tick(hunter, hunter.carriedKit().bolt(), vampire);
          context.assertTrue(hunter.belt().loaded(), "the reload finishes");
          context.assertEquals(hunter.belt().bolts(), 6, "the reload takes a bolt");
          final int left = hunter.belt().bolts();
          for (int bolt = 0; bolt < left; bolt++) {
            hunter.belt().takeBolt();
          }
          context.assertEquals(hunter.belt().bolts(), 0, "the pouch is empty");
          context.assertTrue(Sidearm.fire(hunter, vampire, 0.0F), "the last loaded bolt fires");
          sidearm.tick(hunter, hunter.carriedKit().bolt(), vampire);
          context.assertFalse(
              HandCrossbowItem.reloading(hunter), "a hunter with no bolts left does not reload");
          context.complete();
        });
  }
}
