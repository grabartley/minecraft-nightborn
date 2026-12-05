package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.ammo.BoltEntity;
import com.grahambartley.nightborn.config.WardSettings;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedState;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.guild.CrossbowGoal;
import com.grahambartley.nightborn.guild.FinishGoal;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterAction;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.guild.build.HunterSkills;
import com.grahambartley.nightborn.holy.HolyWater;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import com.grahambartley.nightborn.ward.WardTags;
import com.grahambartley.nightborn.ward.Wards;
import java.util.Map;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class HunterTacticsGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final String SLAYER_KIT = "nightborn:slayer";
  static final String SEEKER_KIT = "nightborn:seeker";
  static final String FAITHFUL_KIT = "nightborn:faithful";
  static final int SWAP = HunterAction.SHEATHE_WEAPON.lengthTicks();
  static final int DRAWN_FOR = 100;
  static final int RAISE_LIMIT = 120;
  static final int LOWERED = WardSettings.CRUCIFIX_RAISE_SECONDS.defaultValue() * 20 + 1;

  private static HunterEntity hunter(final TestContext context, final BlockPos pos) {
    return hunter(context, pos, TestHunters::unskilled);
  }

  private static HunterEntity hunter(
      final TestContext context,
      final BlockPos pos,
      final BiConsumer<TestContext, LivingEntity> swear) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, pos);
    hunter.setAiDisabled(true);
    swear.accept(context, hunter);
    return hunter;
  }

  private static VampireEntity vampire(final TestContext context, final BlockPos pos) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, pos);
    vampire.setAiDisabled(true);
    return vampire;
  }

  private static void fight(final HunterEntity hunter, final int ticks) {
    for (int tick = 0; tick < ticks; tick++) {
      hunter.fight();
    }
  }

  private static boolean goesToStake(final HunterEntity hunter) {
    final FinishGoal<HunterEntity> finish = new FinishGoal<>(hunter);
    if (!finish.canStart()) {
      return false;
    }
    finish.start();
    return true;
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void aCrossbowHunterLoosesAStakeBoltPartWayThroughItsShot(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(1, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(7, 2, 4));
    context.runAtTick(
        START,
        () -> {
          hunter.arm(SEEKER_KIT);
          hunter.setTarget(vampire);
          fight(hunter, 1);
          context.assertTrue(
              hunter.getMainHandStack().getItem() instanceof CrossbowItem, "it draws a crossbow");
          hunter.shootAt(vampire, 1.0F);
          fight(hunter, HunterAction.CROSSBOW_SHOT.releaseTick() - 1);
          context.assertEquals(
              hunter.action(), HunterAction.CROSSBOW_SHOT, "it shows the shot while it aims");
          context.assertTrue(
              context
                  .getWorld()
                  .getEntitiesByClass(BoltEntity.class, context.getTestBox(), bolt -> true)
                  .isEmpty(),
              "nothing flies before the release");
          fight(hunter, 1);
          context.assertEquals(
              context
                  .getWorld()
                  .getEntitiesByClass(
                      BoltEntity.class, context.getTestBox(), bolt -> bolt.getOwner() == hunter)
                  .size(),
              1,
              "one bolt leaves at the release");
          fight(hunter, HunterAction.CROSSBOW_SHOT.lengthTicks());
          context.assertFalse(hunter.action() == HunterAction.CROSSBOW_SHOT, "and the shot ends");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void aHunterKeepsItsHandsEmptyUntilItHuntsAndPutsItsWeaponAwayAfter(
      final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(1, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(7, 2, 2));
    context.runAtTick(
        START,
        () -> {
          hunter.arm(SLAYER_KIT);
          fight(hunter, 1);
          context.assertFalse(hunter.armed(), "a hunter with nothing to hunt is at ease");
          context.assertTrue(hunter.getMainHandStack().isEmpty(), "with nothing in its hand");
          hunter.setTarget(vampire);
          fight(hunter, 1);
          context.assertTrue(hunter.armed(), "it readies itself when it hunts");
          context.assertTrue(
              hunter.getMainHandStack().isOf(GearItems.HUNTING_KNIFE), "and draws its knife");
          hunter.setTarget(null);
          fight(hunter, DRAWN_FOR - 1);
          context.assertTrue(hunter.armed(), "it stays ready for a while after");
          fight(hunter, 1);
          context.assertFalse(hunter.armed(), "then stands at ease again");
          context.assertTrue(hunter.getMainHandStack().isEmpty(), "and puts its knife away");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void onlyAHunterWithABoltStandsOffToShoot(final TestContext context) {
    final HunterEntity archer = hunter(context, new BlockPos(1, 2, 2));
    final HunterEntity staker = hunter(context, new BlockPos(1, 2, 6));
    final VampireEntity vampire = vampire(context, new BlockPos(7, 2, 4));
    context.runAtTick(
        START,
        () -> {
          archer.arm(SEEKER_KIT);
          staker.arm(SLAYER_KIT);
          archer.setTarget(vampire);
          staker.setTarget(vampire);
          context.assertTrue(
              new CrossbowGoal(archer, archer::standsOff).canStart(),
              "a crossbow hunter stands off and shoots");
          context.assertFalse(
              new CrossbowGoal(staker, staker::standsOff).canStart(),
              "a knife hunter closes in instead");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = RAISE_LIMIT)
  public void aHunterRaisesItsCrucifixAtAVampireInReachAndLowersItAfter(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(3, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(5, 2, 4));
    context.runAtTick(
        START,
        () -> {
          hunter.arm(SLAYER_KIT);
          context.assertFalse(Wards.wards(hunter), "it holds no crucifix with nothing to hunt");
          hunter.setTarget(vampire);
          fight(hunter, 1);
          context.assertTrue(CrucifixRaising.raised(hunter), "it raises a crucifix at the vampire");
          context.assertEquals(hunter.action(), HunterAction.RAISE_CRUCIFIX, "and shows it raised");
        });
    context.runAtTick(
        START + LOWERED,
        () -> {
          fight(hunter, 1);
          context.assertFalse(CrucifixRaising.raised(hunter), "it lowers after its time");
          context.assertTrue(CrucifixRaising.resting(hunter), "and rests the arm");
          context.assertEquals(hunter.action(), HunterAction.LOWER_CRUCIFIX, "showing it lower");
          fight(hunter, HunterAction.LOWER_TICKS);
          context.assertFalse(CrucifixRaising.raised(hunter), "it does not rise while resting");
          context.assertFalse(Wards.wards(hunter), "it puts the crucifix away after");
          context.assertEquals(hunter.action(), HunterAction.NONE, "and drops its arm");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void aHunterDrawsItsStakeForADownedVampireAndFinishesItInOneBlow(
      final TestContext context) {
    final HunterEntity staker = hunter(context, new BlockPos(3, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(4, 2, 4));
    context.runAtTick(
        START,
        () -> {
          staker.arm(SLAYER_KIT);
          staker.setTarget(vampire);
          fight(staker, 1);
          context.assertTrue(
              staker.getMainHandStack().isOf(GearItems.HUNTING_KNIFE), "it fights with its knife");
          vampire.setAttached(Downed.TYPE, new DownedState(DownedState.Phase.DOWNED, 200));
          context.assertTrue(goesToStake(staker), "it goes to stake the downed vampire");
          fight(staker, 1);
          context.assertEquals(
              staker.action(), HunterAction.SHEATHE_WEAPON, "it sheathes the knife first");
          fight(staker, SWAP);
          context.assertEquals(staker.action(), HunterAction.DRAW_WEAPON, "then draws");
          context.assertTrue(
              staker.getMainHandStack().isOf(GearItems.WOODEN_STAKE),
              "it draws the stake for a downed vampire");
          staker.tryAttack(vampire);
          context.assertFalse(vampire.isAlive(), "one blow of the stake finishes it");
          staker.setTarget(null);
          fight(staker, SWAP * 2 + 1);
          context.assertTrue(
              staker.getMainHandStack().isOf(GearItems.HUNTING_KNIFE),
              "then it takes up its knife again");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void aHunterThrowsHolyWaterAtAVampireOutOfReach(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(1, 2, 4), TestHunters::master);
    final VampireEntity vampire = vampire(context, new BlockPos(7, 2, 4));
    context.runAtTick(
        START,
        () -> {
          hunter.arm(FAITHFUL_KIT);
          hunter.setTarget(vampire);
          fight(hunter, 1);
          context.assertEquals(
              hunter.action(), HunterAction.THROW_HOLY_WATER, "it winds up a throw");
          context.assertTrue(
              HolyWater.isHolyWater(hunter.getOffHandStack()), "with holy water in its off hand");
          fight(hunter, HunterAction.THROW_HOLY_WATER.releaseTick());
          context.assertEquals(
              context
                  .getWorld()
                  .getEntitiesByClass(
                      PotionEntity.class,
                      context.getTestBox(),
                      potion -> HolyWater.isHolyWater(potion.getStack()))
                  .size(),
              1,
              "one flask of holy water is in the air");
          context.assertTrue(
              hunter.getOffHandStack().isIn(WardTags.CRUCIFIXES),
              "and takes up its crucifix again");
          context.assertEquals(hunter.belt().holyWater(), 2, "with one flask fewer on its belt");
          fight(hunter, HunterAction.THROW_HOLY_WATER.lengthTicks() * 2);
          context.assertEquals(
              context
                  .getWorld()
                  .getEntitiesByClass(
                      PotionEntity.class,
                      context.getTestBox(),
                      potion -> HolyWater.isHolyWater(potion.getStack()))
                  .size(),
              1,
              "it does not throw again straight away");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void aHunterSavedWithAWeaponInHandLoadsAtEaseWithEmptyHands(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(4, 2, 4));
    context.runAtTick(
        START,
        () -> {
          hunter.equipStack(EquipmentSlot.MAINHAND, new ItemStack(GearItems.WOODEN_STAKE));
          final NbtCompound saved = new NbtCompound();
          hunter.writeNbt(saved);
          final HunterEntity loaded = GuildMobs.HUNTER.create(context.getWorld());
          loaded.readNbt(saved);
          loaded.fight();
          context.assertFalse(loaded.armed(), "a loaded hunter with nothing to hunt is at ease");
          context.assertTrue(loaded.getMainHandStack().isEmpty(), "with nothing in its hand");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void onlyTheNearestHunterDrawsItsStakeForADownedVampire(final TestContext context) {
    final HunterEntity near = hunter(context, new BlockPos(3, 2, 4));
    final HunterEntity far = hunter(context, new BlockPos(1, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(4, 2, 4));
    context.runAtTick(
        START,
        () -> {
          near.arm(SLAYER_KIT);
          far.arm(FAITHFUL_KIT);
          near.setTarget(vampire);
          far.setTarget(vampire);
          fight(near, 1);
          fight(far, 1);
          vampire.setAttached(Downed.TYPE, new DownedState(DownedState.Phase.DOWNED, 200));
          context.assertTrue(goesToStake(near), "the nearest goes to stake it");
          context.assertFalse(goesToStake(far), "the other does not");
          fight(near, SWAP + 1);
          fight(far, SWAP + 1);
          context.assertTrue(
              near.getMainHandStack().isOf(GearItems.WOODEN_STAKE), "the nearest draws its stake");
          context.assertTrue(
              far.getMainHandStack().isOf(GearItems.HUNTING_KNIFE), "the other keeps its knife");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 40)
  public void aSeekerTakesItsKnifeInsideFourBlocksAndItsCrossbowBeyondSix(
      final TestContext context) {
    final HunterEntity seeker = hunter(context, new BlockPos(1, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(8, 2, 4));
    context.runAtTick(
        START,
        () -> {
          seeker.arm(SEEKER_KIT);
          seeker.setTarget(vampire);
          fight(seeker, 1);
          context.assertTrue(
              seeker.getMainHandStack().getItem() instanceof CrossbowItem, "it shoots from afar");
          vampire.refreshPositionAndAngles(
              context.getAbsolute(new Vec3d(4.5, 2.0, 4.5)), 0.0F, 0.0F);
          fight(seeker, SWAP * 3);
          context.assertTrue(
              seeker.getMainHandStack().isOf(GearItems.HUNTING_KNIFE),
              "it takes its knife close in");
          context.assertFalse(seeker.standsOff(), "and stops shooting");
          vampire.refreshPositionAndAngles(
              context.getAbsolute(new Vec3d(8.5, 2.0, 4.5)), 0.0F, 0.0F);
          fight(seeker, SWAP * 3);
          context.assertTrue(
              seeker.getMainHandStack().getItem() instanceof CrossbowItem,
              "and its crossbow again beyond six blocks");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 20)
  public void aHunterSavedWithAnOldKitTakesTheKitOfItsFirstPath(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(4, 2, 4), (c, h) -> {});
    hunter.rollFrom(Map.of(HunterBuildGameTest.INITIATE, 1));
    context.runAtTick(
        START,
        () -> {
          final NbtCompound saved = new NbtCompound();
          hunter.writeNbt(saved);
          saved.putString("Kit", "nightborn:raid_silver");
          final HunterEntity loaded = GuildMobs.HUNTER.create(context.getWorld());
          loaded.readNbt(saved);
          loaded.tick();
          context.assertTrue(loaded.carriedKit() != null, "it carries a kit again");
          context.assertEquals(
              loaded.carriedKit().path(),
              HunterSkills.firstPath(loaded),
              "the kit of its first path");
          context.complete();
        });
  }
}
