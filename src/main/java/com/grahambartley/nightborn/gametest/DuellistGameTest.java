package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedState;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.guild.FinishGoal;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.guild.OpenWindowGoal;
import com.grahambartley.nightborn.guild.Sidearm;
import com.grahambartley.nightborn.hold.HoldKind;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.brain.Intent;
import com.grahambartley.nightborn.mob.brain.Intents;
import com.grahambartley.nightborn.mob.goal.DuelMeleeGoal;
import com.grahambartley.nightborn.mob.goal.RecoverGoal;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class DuellistGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int RECOVER_TICKS = 6 * 20;
  static final int WAIT_TICKS = 10;
  static final int OPEN_WAIT = 30;
  static final int STAGGER_TICKS = 20;
  static final Identifier ADULT = Identifier.of(Nightborn.MOD_ID, "adult");

  private static <T extends MobEntity> T still(final T mob) {
    mob.setAiDisabled(true);
    return mob;
  }

  private static VampireEntity adult(final TestContext context, final BlockPos at) {
    final VampireEntity vampire = still(context.spawnEntity(NightbornMobs.VAMPIRE, at));
    vampire.becomeStage(ADULT);
    return vampire;
  }

  private static HunterEntity hunter(final TestContext context, final BlockPos at) {
    return still(context.spawnEntity(GuildMobs.HUNTER, at));
  }

  private static PrioritizedGoal recover(final VampireEntity vampire) {
    return vampire.goalSelector.getGoals().stream()
        .filter(goal -> goal.getGoal() instanceof RecoverGoal)
        .findFirst()
        .orElseThrow();
  }

  private static void runsItsCourse(final TestContext context, final PrioritizedGoal recover) {
    for (int tick = 0; tick < RECOVER_TICKS && recover.shouldContinue(); tick++) {
      recover.tick();
    }
    context.assertFalse(recover.shouldContinue(), "recovering ends within six seconds");
    recover.stop();
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aVampireLeavesARaisedCrucifixAndReturns(final TestContext context) {
    final VampireEntity vampire = adult(context, new BlockPos(4, 2, 2));
    final HunterEntity hunter = hunter(context, new BlockPos(4, 2, 6));
    context.runAtTick(
        START,
        () -> {
          vampire.setTarget(hunter);
          hunter.equipStack(EquipmentSlot.OFFHAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
          context.assertTrue(
              CrucifixRaising.raise(hunter, Hand.OFF_HAND, ServerConfigService.current().wards()),
              "the hunter raises its crucifix");
          final PrioritizedGoal recover = recover(vampire);
          context.assertTrue(recover.canStart(), "a raised crucifix in reach sends it off");
          recover.start();
          context.assertEquals(Intents.read(vampire), Intent.RECOVER, "it thinks to recover");
          runsItsCourse(context, recover);
          context.assertFalse(recover.canStart(), "it rests before it breaks off again");
          context.assertEquals(Intents.read(vampire), Intent.FIGHT, "it returns to the fight");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aVampireBelowHalfHealthRecoversAndReturns(final TestContext context) {
    final VampireEntity vampire = adult(context, new BlockPos(4, 2, 2));
    final HunterEntity hunter = hunter(context, new BlockPos(4, 2, 6));
    context.runAtTick(
        START,
        () -> {
          vampire.setTarget(hunter);
          vampire.setHealth(vampire.getMaxHealth() * 0.4F);
          vampire.damage(hunter.getDamageSources().mobAttack(hunter), 1.0F);
          final PrioritizedGoal recover = recover(vampire);
          context.assertTrue(recover.canStart(), "a hurt vampire still being hit breaks off");
          recover.start();
          context.assertEquals(Intents.read(vampire), Intent.RECOVER, "it thinks to recover");
          vampire.heal(vampire.getMaxHealth() * 0.16F);
          context.assertFalse(recover.shouldContinue(), "15% back ends it");
          recover.stop();
          context.assertEquals(Intents.read(vampire), Intent.FIGHT, "it returns to the fight");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void theNearestFreeHunterStakesADownedVampire(final TestContext context) {
    final VampireEntity vampire = adult(context, new BlockPos(4, 2, 4));
    final HunterEntity pressed = hunter(context, new BlockPos(4, 2, 2));
    final HunterEntity free = hunter(context, new BlockPos(7, 2, 7));
    final ZombieEntity zombie =
        still(context.spawnEntity(EntityType.ZOMBIE, new BlockPos(3, 2, 2)));
    context.runAtTick(
        START,
        () -> {
          pressed.arm("nightborn:slayer");
          free.arm("nightborn:slayer");
          context.assertTrue(pressed.carriesStake() && free.carriesStake(), "both carry stakes");
          zombie.setTarget(pressed);
          pressed.setTarget(vampire);
          free.setTarget(vampire);
          vampire.setAttached(Downed.TYPE, new DownedState(DownedState.Phase.DOWNED, 200));
          final FinishGoal<HunterEntity> pressedGoal = new FinishGoal<>(pressed);
          final FinishGoal<HunterEntity> freeGoal = new FinishGoal<>(free);
          context.assertFalse(pressedGoal.canStart(), "the nearer hunter is fought in melee");
          context.assertTrue(pressed.getTarget() == null, "it leaves the vampire to the other");
          context.assertTrue(freeGoal.canStart(), "the free hunter goes to stake");
          freeGoal.start();
          context.assertTrue(free.getTarget() == vampire, "it takes the downed vampire");
          free.equipStack(EquipmentSlot.MAINHAND, new ItemStack(GearItems.WOODEN_STAKE));
          vampire.damage(free.getDamageSources().mobAttack(free), 1.0F);
          context.assertTrue(vampire.isDead(), "its stake finishes the vampire");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + WAIT_TICKS + 5)
  public void aHunterHoldsItsShotForAWindUp(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(4, 2, 1));
    final VampireEntity vampire = adult(context, new BlockPos(4, 2, 5));
    final Sidearm sidearm = new Sidearm();
    final OpenWindowGoal<HunterEntity> open = new OpenWindowGoal<>(hunter);
    context.runAtTick(
        START,
        () -> {
          TestHunters.ranked(context, hunter, 1);
          hunter.earn(0.0F);
          hunter.arm("nightborn:slayer");
          hunter.equipStack(
              EquipmentSlot.OFFHAND, sidearm.stack(hunter, hunter.carriedKit().bolt()));
          hunter.setTarget(vampire);
          context.assertTrue(open.canStart(), "a loaded hunter close to a free vampire waits");
          open.start();
        });
    context.runAtTick(
        START + WAIT_TICKS,
        () -> {
          for (int tick = 0; tick < WAIT_TICKS; tick++) {
            open.tick();
          }
          context.assertTrue(open.shouldContinue(), "it stands ready");
          context.assertTrue(hunter.belt().loaded(), "it has not spent its shot");
          for (int tick = WAIT_TICKS; tick < OPEN_WAIT; tick++) {
            open.tick();
          }
          context.assertFalse(
              open.shouldContinue(), "after a second and a half it goes back to blows");
          open.stop();
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aHunterSwingsAgainAtOnceWhenItsFoeIsInReach(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(4, 2, 3));
    final VampireEntity vampire = adult(context, new BlockPos(4, 2, 4));
    final DuelMeleeGoal melee = new DuelMeleeGoal(hunter, 1.0);
    context.runAtTick(
        START,
        () -> {
          hunter.setTarget(vampire);
          context.assertTrue(melee.canStart(), "it closes on a foe in reach");
          melee.start();
          melee.stop();
          context.assertTrue(melee.canStart(), "and takes it up again in the same tick");
          hunter.onAttacking(vampire);
          melee.start();
          final float before = vampire.getHealth();
          melee.tick();
          context.assertEquals(
              vampire.getHealth(), before, "but waits out its weapon before the next blow");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + STAGGER_TICKS + 10)
  public void aVampireBreaksOffWhenAStaggerOnItEnds(final TestContext context) {
    final VampireEntity vampire = adult(context, new BlockPos(4, 2, 2));
    final HunterEntity hunter = hunter(context, new BlockPos(4, 2, 6));
    context.runAtTick(
        START,
        () -> {
          vampire.setTarget(hunter);
          context.assertTrue(
              Holds.hold(hunter, vampire, HoldKind.STAGGER, STAGGER_TICKS), "it is staggered");
          context.assertFalse(recover(vampire).canStart(), "not while the stagger holds it");
        });
    context.runAtTick(
        START + STAGGER_TICKS + 2,
        () -> {
          context.assertFalse(Holds.still(vampire), "the stagger has ended");
          final PrioritizedGoal recover = recover(vampire);
          context.assertTrue(recover.canStart(), "it breaks off once it is free");
          recover.start();
          context.assertEquals(Intents.read(vampire), Intent.RECOVER, "it thinks to recover");
          recover.stop();
          context.complete();
        });
  }
}
