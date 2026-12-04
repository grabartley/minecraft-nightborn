package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.config.DismembermentSettings;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.CrawlRules;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.LostPart;
import com.grahambartley.nightborn.dismember.Regrow;
import com.grahambartley.nightborn.dismember.Regrowth;
import com.grahambartley.nightborn.dismember.WoundSearing;
import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedState;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.VampireLordEntity;
import com.grahambartley.nightborn.mob.goal.RetreatGoal;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.HealPower;
import com.grahambartley.nightborn.skill.Mending;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class DismembermentGameTest implements FabricGameTest {

  static final String SURE_CUT_BATCH = "dismemberment-sure-cut";
  static final double ARM_OFFSET = 0.25;
  static final double ARM_HEIGHT_SHARE = 0.56;
  static final double HEAD_HEIGHT_SHARE = 0.9;

  private static int chanceBefore;

  @BeforeBatch(batchId = SURE_CUT_BATCH)
  public void everyOpenBlowCuts(final ServerWorld world) {
    chanceBefore = ServerConfigService.current().dismemberment().severChance();
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current().with(DismembermentSettings.SEVER_CHANCE, 100));
  }

  @AfterBatch(batchId = SURE_CUT_BATCH)
  public void restoreChance(final ServerWorld world) {
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current().with(DismembermentSettings.SEVER_CHANCE, chanceBefore));
  }

  @GameTest(templateName = GoreGameTest.ARENA, batchId = SURE_CUT_BATCH)
  public void twoPlayersStrikingInOneTickTakeOnePartAtMost(final TestContext context) {
    final HunterEntity hunter = initiate(context, new BlockPos(3, 2, 3));
    hunter.setAiDisabled(true);
    for (final EquipmentSlot slot : EquipmentSlot.values()) {
      hunter.equipStack(slot, ItemStack.EMPTY);
    }
    hunter.setYaw(0.0F);
    hunter.setBodyYaw(0.0F);
    hunter.setHealth(hunter.getMaxHealth() * 0.55F);
    final ServerPlayerEntity right = swordAt(context, hunter, -ARM_OFFSET);
    final ServerPlayerEntity left = swordAt(context, hunter, ARM_OFFSET);
    final float blow = hunter.getMaxHealth() * 0.25F;
    hunter.damage(context.getWorld().getDamageSources().playerAttack(right), blow);
    hunter.timeUntilRegen = 0;
    hunter.damage(context.getWorld().getDamageSources().playerAttack(left), blow);
    final long lost =
        Arrays.stream(BodyPart.values())
            .filter(part -> Dismemberment.missing(hunter, part))
            .count();
    context.assertTrue(hunter.isAlive(), "the hunter lives through both blows");
    context.assertEquals(1L, lost, "parts lost to two blows in one tick");
    context.assertTrue(
        Dismemberment.missing(hunter, BodyPart.RIGHT_ARM),
        "the first blow takes the arm it was aimed at");
    context.complete();
  }

  @GameTest(templateName = GoreGameTest.ARENA, tickLimit = 180)
  public void aHumanBleedsToOneHeartAndAWoundCanBeBound(final TestContext context) {
    final HunterEntity hunter = initiate(context, new BlockPos(3, 2, 3));
    hunter.setAiDisabled(true);
    context.waitAndRun(
        5L,
        () -> {
          hunter.setHealth(3.0F);
          Dismemberment.sever(hunter, BodyPart.LEFT_ARM);
          context.assertTrue(Wounds.bleeding(hunter), "a fresh cut bleeds");
        });
    context.waitAndRun(
        145L,
        () -> {
          context.assertEquals(hunter.getHealth(), 2.0F, "health after bleeding a while");
          context.assertTrue(Wounds.bleeding(hunter), "the wound is still open");
          Mending.start(hunter, new HealPower(6.0F, 80, true));
          context.assertFalse(Wounds.bleeding(hunter), "a bound wound stops bleeding");
          context.assertTrue(
              Dismemberment.missing(hunter, BodyPart.LEFT_ARM), "the arm is still gone");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA, tickLimit = TestPlayers.READY + 20)
  public void fireToAWoundSearsItShutForAHeart(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.human(context, new BlockPos(3, 2, 3));
    final ItemStack flint = new ItemStack(Items.FLINT_AND_STEEL);
    player.setStackInHand(Hand.MAIN_HAND, flint);
    context.waitAndRun(
        TestPlayers.READY,
        () -> {
          player.setHealth(20.0F);
          Dismemberment.sever(player, BodyPart.LEFT_ARM);
          WoundSearing.sear(player, context.getWorld(), Hand.MAIN_HAND);
          context.assertFalse(Wounds.bleeding(player), "a seared wound stops bleeding");
          context.assertEquals(player.getHealth(), 18.0F, "health after searing");
          context.assertEquals(flint.getDamage(), 1, "flint and steel wear");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA, tickLimit = TestPlayers.READY + 20)
  public void aLostSwordArmDropsTheBladeOnceAndTheOtherHandFights(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.human(context, new BlockPos(3, 2, 3));
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TORCH, 3));
    context.waitAndRun(
        TestPlayers.READY,
        () -> {
          final double pace = player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED);
          Dismemberment.sever(player, BodyPart.RIGHT_ARM);
          final List<ItemEntity> dropped =
              context
                  .getWorld()
                  .getEntitiesByClass(
                      ItemEntity.class,
                      context.getTestBox(),
                      item -> item.getStack().isOf(Items.IRON_SWORD));
          context.assertEquals(1, dropped.size(), "swords on the ground");
          context.assertEquals(1, dropped.get(0).getStack().getCount(), "swords dropped");
          context.assertEquals(Arm.LEFT, player.getMainArm(), "the fighting arm");
          context.assertTrue(
              player.getMainHandStack().isOf(Items.TORCH), "the left hand keeps its torch");
          context.assertTrue(player.getOffHandStack().isEmpty(), "the lost hand holds nothing");
          context.assertTrue(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) < pace,
              "blows with the off hand are slower");
          Dismemberment.restore(player);
          context.assertEquals(
              pace,
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED),
              "attack speed once the arm is back");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void aLostLegSlowsAndBarsSprintingUntilItReturns(final TestContext context) {
    final HunterEntity hunter = initiate(context, new BlockPos(3, 2, 3));
    hunter.setAiDisabled(true);
    final double pace = hunter.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    Dismemberment.sever(hunter, BodyPart.LEFT_LEG);
    context.assertTrue(
        hunter.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) < pace * 0.61,
        "a one-legged hunter is much slower");
    hunter.setSprinting(true);
    context.assertFalse(hunter.isSprinting(), "a one-legged hunter cannot sprint");
    Dismemberment.restore(hunter);
    context.assertEquals(
        pace,
        hunter.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED),
        "speed once the leg is back");
    hunter.setSprinting(true);
    context.assertTrue(hunter.isSprinting(), "a whole hunter can sprint");
    context.complete();
  }

  @GameTest(templateName = GoreGameTest.ARENA, tickLimit = 20)
  public void aLeglessHunterCrawlsUnderAOneBlockGapAndStandsOnlyWithRoom(
      final TestContext context) {
    final BlockPos spot = new BlockPos(3, 2, 3);
    final BlockPos above = spot.up();
    final HunterEntity hunter = initiate(context, spot);
    hunter.setAiDisabled(true);
    Dismemberment.sever(hunter, BodyPart.LEFT_LEG);
    Dismemberment.sever(hunter, BodyPart.RIGHT_LEG);
    context.runAtTick(
        2,
        () -> {
          context.assertTrue(
              hunter.getPose() == EntityPose.SWIMMING, "a legless hunter drops to a crawl");
          context.assertTrue(
              hunter.getHeight() <= CrawlRules.HEIGHT,
              "a crawling hunter is no taller than a swimmer");
          context.setBlockState(above, Blocks.STONE);
          context.assertTrue(
              context.getWorld().isSpaceEmpty(hunter), "a crawling hunter fits a one-block gap");
          Dismemberment.restore(hunter);
        });
    context.runAtTick(
        4,
        () -> {
          context.assertTrue(
              hunter.getPose() == EntityPose.SWIMMING, "a whole hunter stays low under a ceiling");
          context.setBlockState(above, Blocks.AIR);
        });
    context.runAtTick(
        6,
        () -> {
          context.assertTrue(
              hunter.getPose() == EntityPose.STANDING, "a whole hunter stands where there is room");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void aOneArmedCrossbowHunterNoLongerStandsOffToShoot(final TestContext context) {
    final HunterEntity hunter = initiate(context, new BlockPos(3, 2, 3));
    hunter.setAiDisabled(true);
    hunter.arm("nightborn:crossbow");
    context.assertTrue(hunter.standsOff(), "a whole crossbow hunter stands off to shoot");
    Dismemberment.sever(hunter, BodyPart.LEFT_ARM);
    context.assertFalse(hunter.standsOff(), "a one-armed crossbow hunter closes to fight");
    context.complete();
  }

  @GameTest(templateName = GoreGameTest.ARENA, batchId = SURE_CUT_BATCH)
  public void aKillingBlowToTheHeadBeheadsAHunter(final TestContext context) {
    final HunterEntity hunter = initiate(context, new BlockPos(3, 2, 3));
    bare(hunter);
    hunter.setHealth(2.0F);
    final ServerPlayerEntity player = swordAt(context, hunter, 0.0, HEAD_HEIGHT_SHARE);
    hunter.damage(
        context.getWorld().getDamageSources().playerAttack(player), hunter.getMaxHealth() * 0.5F);
    context.assertFalse(hunter.isAlive(), "a beheaded hunter dies");
    context.assertTrue(Dismemberment.missing(hunter, BodyPart.HEAD), "the head is gone");
    context.complete();
  }

  @GameTest(templateName = GoreGameTest.ARENA, batchId = SURE_CUT_BATCH)
  public void aBeheadedVampireIsDownedTwiceAsLong(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(3, 2, 3));
    bare(vampire);
    vampire.setHealth(2.0F);
    final ServerPlayerEntity player = swordAt(context, vampire, 0.0, HEAD_HEIGHT_SHARE);
    vampire.damage(
        context.getWorld().getDamageSources().playerAttack(player),
        vampire.getMaxHealth()
            * 0.5F
            * 100.0F
            / ServerConfigService.current().combat().feudDamageToVampires());
    final DownedState downed = Downed.state(vampire);
    context.assertTrue(vampire.isAlive(), "a beheaded vampire lives");
    context.assertTrue(Dismemberment.missing(vampire, BodyPart.HEAD), "the head is gone");
    context.assertTrue(downed != null && downed.isDowned(), "a beheaded vampire is downed");
    context.assertEquals(
        ServerConfigService.current().downed().downedSeconds() * 20 * 2,
        downed.ticksLeft(),
        "downed ticks after a beheading");
    context.complete();
  }

  private static HunterEntity initiate(final TestContext context, final BlockPos spot) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, spot);
    hunter.rollFrom(Map.of(HunterBuildGameTest.INITIATE, 1));
    return hunter;
  }

  private static void bare(final MobEntity mob) {
    mob.setAiDisabled(true);
    for (final EquipmentSlot slot : EquipmentSlot.values()) {
      mob.equipStack(slot, ItemStack.EMPTY);
    }
    mob.setYaw(0.0F);
    mob.setBodyYaw(0.0F);
  }

  private static ServerPlayerEntity swordAt(
      final TestContext context, final HunterEntity hunter, final double side) {
    return swordAt(context, hunter, side, ARM_HEIGHT_SHARE);
  }

  private static ServerPlayerEntity swordAt(
      final TestContext context,
      final LivingEntity target,
      final double side,
      final double height) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
    player.refreshPositionAndAngles(
        target.getX() + side, target.getY(), target.getZ() + 2.0, 180.0F, 0.0F);
    player.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        new Vec3d(
            target.getX() + side, target.getY() + target.getHeight() * height, target.getZ()));
    return player;
  }

  @GameTest(templateName = GoreGameTest.ARENA, tickLimit = 60)
  public void aFedVampireGrowsALostArmBack(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(3, 2, 3));
    vampire.setAiDisabled(true);
    context.waitAndRun(
        5L,
        () -> {
          BloodAttachment.set(vampire, BloodAttachment.FULL);
          vampire.setAttached(
              Dismemberment.TYPE,
              new BodyState(
                  Map.of(
                      BodyPart.LEFT_ARM, LostPart.missing(0L, 0).regrowing(new Regrow(1, 24_000))),
                  BodyState.NEVER));
        });
    context.waitAndRun(
        30L,
        () -> {
          context.assertFalse(
              Dismemberment.missing(vampire, BodyPart.LEFT_ARM), "the arm has grown back");
          context.assertTrue(Dismemberment.state(vampire).whole(), "nothing is left to regrow");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void drainingAVictimDryFinishesANearlyGrownArm(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(3, 2, 3));
    vampire.setAiDisabled(true);
    vampire.setAttached(
        Dismemberment.TYPE,
        new BodyState(
            Map.of(
                BodyPart.RIGHT_ARM, LostPart.missing(0L, 0).regrowing(new Regrow(2_400, 24_000))),
            BodyState.NEVER));
    Regrowth.drained(vampire);
    context.assertFalse(
        Dismemberment.missing(vampire, BodyPart.RIGHT_ARM), "a tenth of a day comes off the arm");
    context.complete();
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void aDayInACoffinBringsEveryPartBack(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(3, 2, 3));
    vampire.setAiDisabled(true);
    Dismemberment.sever(vampire, BodyPart.LEFT_LEG);
    Dismemberment.sever(vampire, BodyPart.RIGHT_ARM);
    Regrowth.rested(vampire);
    context.assertTrue(Dismemberment.state(vampire).whole(), "every part is back after rest");
    context.complete();
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void aMaimedVampireFleesAtFullHealthAndALordStands(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(2, 2, 2));
    final VampireLordEntity lord =
        context.spawnEntity(NightbornMobs.VAMPIRE_LORD, new BlockPos(4, 2, 4));
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(3, 2, 3));
    vampire.setAiDisabled(true);
    lord.setAiDisabled(true);
    hunter.setAiDisabled(true);
    final RetreatGoal vampireFlight = sureFlight(vampire);
    final RetreatGoal lordFlight = sureFlight(lord);
    context.waitAndRun(
        5L,
        () -> {
          vampire.setTarget(hunter);
          lord.setTarget(hunter);
          context.assertFalse(vampireFlight.wants(), "a whole vampire at full health fights on");
          Dismemberment.sever(vampire, BodyPart.LEFT_ARM);
          Dismemberment.sever(lord, BodyPart.LEFT_ARM);
          vampire.setHealth(vampire.getMaxHealth());
          context.assertTrue(vampireFlight.wants(), "a maimed vampire flees at full health");
          context.assertTrue(
              vampire.mobFighting().flight().fleeing(), "its flight is kept for its bat form");
          context.assertFalse(lordFlight.wants(), "a lord fights on with a limb gone");
          context.complete();
        });
  }

  private static RetreatGoal sureFlight(final VampireEntity vampire) {
    return new RetreatGoal(vampire, () -> 0, () -> 100, Optional::empty);
  }
}
