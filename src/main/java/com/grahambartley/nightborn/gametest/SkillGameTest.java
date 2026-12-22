package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.blood.BloodItems;
import com.grahambartley.nightborn.config.FeedingSettings;
import com.grahambartley.nightborn.config.SkillSettings;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedState;
import com.grahambartley.nightborn.feeding.FeedingSessions;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sight.SensePower;
import com.grahambartley.nightborn.skill.PowerCooldownAttachment;
import com.grahambartley.nightborn.skill.PowerUse;
import com.grahambartley.nightborn.skill.Powers;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.SkillAttributes;
import com.grahambartley.nightborn.skill.SkillPurchase;
import com.grahambartley.nightborn.skill.SkillShop;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.Skills;
import com.grahambartley.nightborn.skill.TreeProgress;
import com.grahambartley.nightborn.vampire.VampireTransitions;
import com.grahambartley.nightborn.weakened.Weakened;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public class SkillGameTest implements FabricGameTest {

  static final String BATCH = "skills";
  static final String ARENA = "nightborn:vampire_arena";
  static final Identifier THICK_BLOOD = Identifier.of("nightborn", "core/thick_blood");
  static final Identifier BLOOD_RUSH = Identifier.of("nightborn", "core/blood_rush");
  static final Identifier HEAR_HEARTBEATS = Identifier.of("nightborn", "beast/hear_heartbeats");
  static final Identifier NOBLE = Identifier.of("nightborn", "noble/noble_blood");
  static final Identifier BEAST = Identifier.of("nightborn", "beast/beast_blood");
  static final Identifier OCCULT = Identifier.of("nightborn", "occult/occult_blood");
  static final Identifier THICK_BLOOD_MODIFIER =
      Identifier.of("nightborn", "skill/nightborn/core/thick_blood/0/0");

  @BeforeBatch(batchId = BATCH)
  public void onePointPerBlood(final ServerWorld world) {
    FeedingSessions.clearAll();
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current()
            .with(FeedingSettings.NPC_STRUGGLE_PRESSES, 0)
            .with(
                SkillSettings.BLOOD_EXPERIENCE, SkillSettings.FIRST_POINT_EXPERIENCE.defaultValue())
            .with(
                SkillSettings.DRAIN_BONUS_EXPERIENCE,
                SkillSettings.FIRST_POINT_EXPERIENCE.defaultValue())
            .with(SkillSettings.POINT_COST_RISE, 0));
  }

  @AfterBatch(batchId = BATCH)
  public void restoreSettings(final ServerWorld world) {
    FeedingSessions.clearAll();
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current()
            .with(
                FeedingSettings.NPC_STRUGGLE_PRESSES,
                FeedingSettings.NPC_STRUGGLE_PRESSES.defaultValue())
            .with(SkillSettings.BLOOD_EXPERIENCE, SkillSettings.BLOOD_EXPERIENCE.defaultValue())
            .with(
                SkillSettings.DRAIN_BONUS_EXPERIENCE,
                SkillSettings.DRAIN_BONUS_EXPERIENCE.defaultValue())
            .with(SkillSettings.POINT_COST_RISE, SkillSettings.POINT_COST_RISE.defaultValue()));
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = BATCH, tickLimit = 20)
  public void theShippedTreeLoadsAsData(final TestContext context) {
    final var registries = context.getWorld().getRegistryManager();
    for (final Identifier id : new Identifier[] {THICK_BLOOD, BLOOD_RUSH, NOBLE, BEAST, OCCULT}) {
      context.assertTrue(Skills.skill(registries, id) != null, "skill " + id + " loads");
    }
    context.assertTrue(
        Skills.branches(registries).orElseThrow().stream()
                .filter(b -> b.line() && b.tree() == SkillTree.VAMPIRE)
                .count()
            == 3,
        "three bloodlines load");
    context.assertTrue(
        Skills.skill(registries, HEAR_HEARTBEATS).power().orElseThrow().has(SensePower.class),
        "a power loads with the kind its data names");
    context.complete();
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void theServerRefusesAThirdBloodline(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    SkillAttachment.set(vampire, SkillTree.VAMPIRE, TreeProgress.EMPTY.withEarned(10));
    context.assertEquals(SkillShop.buy(vampire, NOBLE), SkillPurchase.Verdict.ALLOWED, "first");
    context.assertEquals(SkillShop.buy(vampire, BEAST), SkillPurchase.Verdict.ALLOWED, "second");
    context.assertEquals(
        SkillShop.buy(vampire, OCCULT),
        SkillPurchase.Verdict.LINE_LOCKED,
        "a third bloodline is refused");
    final TreeProgress after = SkillAttachment.get(vampire, SkillTree.VAMPIRE);
    context.assertFalse(after.owns(OCCULT), "the third bloodline skill is not owned");
    context.assertEquals(after.free(), 8, "the refused purchase cost nothing");
    TestPlayers.finish(context, vampire);
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void aHunterCannotBuyAVampireSkillWhateverItSends(final TestContext context) {
    final ServerPlayerEntity human = TestPlayers.hunter(context, new BlockPos(3, 2, 4));
    SkillAttachment.set(human, SkillTree.VAMPIRE, TreeProgress.EMPTY.withEarned(10));
    context.assertEquals(
        SkillShop.buy(human, THICK_BLOOD), SkillPurchase.Verdict.WRONG_TREE, "wrong tree");
    context.assertEquals(
        SkillShop.buy(human, Identifier.of("nightborn", "made/up")),
        SkillPurchase.Verdict.UNKNOWN,
        "an invented skill is refused");
    context.assertTrue(
        SkillAttachment.get(human, SkillTree.VAMPIRE).bought().isEmpty(), "nothing was bought");
    TestPlayers.finish(context, human);
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void aBoughtSkillChangesThePlayerAndSurvivesDeath(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    context.runAtTick(
        3,
        () -> {
          final float before = vampire.getMaxHealth();
          context.assertEquals(before, 52.0F, "a fledgling starts with 52 health");
          SkillAttachment.set(vampire, SkillTree.VAMPIRE, TreeProgress.EMPTY.withEarned(1));
          SkillShop.buy(vampire, THICK_BLOOD);
          context.assertEquals(vampire.getMaxHealth(), 54.6F, "Thick Blood adds a twentieth");
          final ServerPlayerEntity respawned =
              context
                  .getWorld()
                  .getServer()
                  .getPlayerManager()
                  .respawnPlayer(vampire, false, Entity.RemovalReason.KILLED);
          context.assertTrue(
              SkillAttachment.get(respawned, SkillTree.VAMPIRE).owns(THICK_BLOOD),
              "the skill is kept through death");
          context.assertTrue(
              respawned
                      .getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)
                      .getModifier(THICK_BLOOD_MODIFIER)
                  != null,
              "and still applies after respawn");
          TestPlayers.finish(context, respawned);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void aCuredVampireKeepsItsTreeButLosesItsBonuses(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    SkillAttachment.set(vampire, SkillTree.VAMPIRE, TreeProgress.EMPTY.withEarned(1));
    SkillShop.buy(vampire, THICK_BLOOD);
    VampireTransitions.makeHuman(vampire);
    context.assertTrue(
        vampire
                .getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)
                .getModifier(THICK_BLOOD_MODIFIER)
            == null,
        "a human gets nothing from vampire skills");
    context.assertTrue(
        SkillAttachment.get(vampire, SkillTree.VAMPIRE).owns(THICK_BLOOD),
        "the vampire tree is set aside, not lost");
    TestPlayers.finish(context, vampire);
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void aModifierFromARemovedSkillIsCleared(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    final Identifier stray = Identifier.of("nightborn", "skill/nightborn/core/removed/0");
    vampire
        .getAttributeInstance(EntityAttributes.GENERIC_ARMOR)
        .addPersistentModifier(
            new EntityAttributeModifier(stray, 5.0, EntityAttributeModifier.Operation.ADD_VALUE));
    SkillAttachment.set(
        vampire,
        SkillTree.VAMPIRE,
        TreeProgress.EMPTY.withEarned(3).buy(Identifier.of("nightborn", "core/removed"), 1, null));
    SkillAttachment.set(
        vampire,
        SkillTree.VAMPIRE,
        SkillAttachment.get(vampire, SkillTree.VAMPIRE)
            .buy(NOBLE, 1, Identifier.of("nightborn", "noble")));
    SkillAttributes.apply(vampire);
    context.assertTrue(
        vampire.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).getModifier(stray) == null,
        "a skill missing from the data gives nothing");
    context.assertTrue(
        vampire
                .getAttributeInstance(EntityAttributes.GENERIC_ARMOR)
                .getModifier(Identifier.of("nightborn", "skill/nightborn/noble/noble_blood/0/0"))
            != null,
        "a skill still in the data keeps applying");
    TestPlayers.finish(context, vampire);
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void aDownedVampireOrASpectatorCannotUsePowers(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    SkillAttachment.set(
        vampire,
        SkillTree.VAMPIRE,
        TreeProgress.EMPTY.withEarned(3).buy(THICK_BLOOD, 1, null).buy(BLOOD_RUSH, 2, null));
    vampire.changeGameMode(GameMode.SPECTATOR);
    context.assertEquals(Powers.use(vampire, 0), PowerUse.Verdict.NO_POWER, "a spectator");
    vampire.changeGameMode(GameMode.SURVIVAL);
    vampire.setAttached(Downed.TYPE, new DownedState(DownedState.Phase.DOWNED, 200));
    context.assertEquals(Powers.use(vampire, 0), PowerUse.Verdict.HELPLESS, "a downed vampire");
    context.assertFalse(vampire.hasStatusEffect(StatusEffects.SPEED), "no effect given");
    TestPlayers.finish(context, vampire);
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 100)
  public void fillingBloodBottlesEarnsPoints(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(2, 2, 4));
    BloodAttachment.set(vampire, 5);
    vampire.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.GLASS_BOTTLE, 4));
    final CowEntity cow = still(context.spawnEntity(EntityType.COW, new BlockPos(3, 2, 4)));
    context.runAtEveryTick(
        () -> {
          if (context.getTick() <= 65) {
            hold(context, vampire, cow);
          }
        });
    context.runAtTick(
        85,
        () -> {
          context.assertEquals(
              vampire.getInventory().count(BloodItems.BLOOD_BOTTLE), 1, "a bottle was filled");
          context.assertEquals(
              SkillAttachment.get(vampire, SkillTree.VAMPIRE).earned(),
              3,
              "bottling the same blood earns the same points");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = BATCH, tickLimit = 20)
  public void boughtSkillsSurviveSaveAndLoad(final TestContext context) {
    final ServerPlayerEntity saved = context.createMockCreativeServerPlayerInWorld();
    final TreeProgress progress =
        TreeProgress.EMPTY.withEarned(5).buy(NOBLE, 1, Identifier.of("nightborn", "noble"));
    SkillAttachment.set(saved, SkillTree.VAMPIRE, progress);
    final NbtCompound nbt = saved.writeNbt(new NbtCompound());
    SkillAttachment.clear(saved);
    saved.readNbt(nbt);
    context.assertEquals(SkillAttachment.get(saved, SkillTree.VAMPIRE), progress, "after load");
    context.complete();
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 100)
  public void sippingEarnsPointsByBloodQuality(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(2, 2, 4));
    BloodAttachment.set(vampire, 5);
    final CowEntity cow = still(context.spawnEntity(EntityType.COW, new BlockPos(3, 2, 4)));
    context.runAtEveryTick(
        () -> {
          if (context.getTick() <= 65) {
            hold(context, vampire, cow);
          }
        });
    context.runAtTick(
        85,
        () -> {
          context.assertTrue(cow.isAlive(), "the cow was only sipped");
          context.assertEquals(
              SkillAttachment.get(vampire, SkillTree.VAMPIRE).earned(),
              3,
              "three sips of animal blood at half worth give three points");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 80)
  public void drainingEarnsTheBonus(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(2, 2, 4));
    BloodAttachment.set(vampire, 5);
    final VillagerEntity victim =
        still(context.spawnEntity(EntityType.VILLAGER, new BlockPos(3, 2, 4)));
    victim.setHealth(3.0F);
    context.runAtEveryTick(
        () -> {
          if (victim.isAlive()) {
            hold(context, vampire, victim);
          }
        });
    context.runAtTick(
        70,
        () -> {
          context.assertFalse(victim.isAlive(), "the villager was drained");
          context.assertEquals(
              SkillAttachment.get(vampire, SkillTree.VAMPIRE).earned(),
              3 + 1,
              "three villager blood plus the drain bonus");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void bloodRushCostsBloodAndCoolsDown(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    SkillAttachment.set(
        vampire, SkillTree.VAMPIRE, TreeProgress.EMPTY.withEarned(3).buy(THICK_BLOOD, 1, null));
    SkillShop.buy(vampire, BLOOD_RUSH);
    BloodAttachment.set(vampire, 10);
    context.assertEquals(Powers.use(vampire, 0), PowerUse.Verdict.READY, "first use");
    context.assertEquals(BloodAttachment.get(vampire), 7, "Blood Rush costs three blood");
    context.assertTrue(vampire.hasStatusEffect(StatusEffects.SPEED), "it gives speed");
    context.assertTrue(vampire.hasStatusEffect(StatusEffects.STRENGTH), "and strength");
    context.assertEquals(Powers.use(vampire, 0), PowerUse.Verdict.COOLING, "second use too soon");
    context.assertEquals(BloodAttachment.get(vampire), 7, "a refused use costs nothing");
    context.assertTrue(
        PowerCooldownAttachment.get(vampire).ticksLeft(BLOOD_RUSH, context.getWorld().getTime())
            > 0,
        "the cooldown is running");
    context.assertEquals(Powers.use(vampire, 1), PowerUse.Verdict.NO_POWER, "empty slot");
    TestPlayers.finish(context, vampire);
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void aHeavilyWeakenedVampireCannotUsePowers(final TestContext context) {
    final ServerPlayerEntity vampire = weakenedBy(context, 52);
    context.runAtTick(
        3,
        () -> {
          context.assertEquals(Powers.use(vampire, 0), PowerUse.Verdict.WEAKENED, "refused");
          context.assertFalse(vampire.hasStatusEffect(StatusEffects.SPEED), "no effect given");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void aLightlyWeakenedVampireStillUsesPowers(final TestContext context) {
    final ServerPlayerEntity vampire = weakenedBy(context, 40);
    context.runAtTick(
        3,
        () -> {
          context.assertEquals(Powers.use(vampire, 0), PowerUse.Verdict.READY, "cast");
          context.assertTrue(vampire.hasStatusEffect(StatusEffects.SPEED), "the effect is given");
          TestPlayers.finish(context, vampire);
        });
  }

  private static ServerPlayerEntity weakenedBy(final TestContext context, final int strength) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    SkillAttachment.set(
        vampire,
        SkillTree.VAMPIRE,
        TreeProgress.EMPTY.withEarned(3).buy(THICK_BLOOD, 1, null).buy(BLOOD_RUSH, 2, null));
    BloodAttachment.set(vampire, 10);
    Weakened.add(vampire, "test", strength, 200);
    return vampire;
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = 20)
  public void anOperatorCanSetPointsAndRefundSkills(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    final var server = context.getWorld().getServer();
    final var source = server.getCommandSource().withLevel(4).withSilent();
    final String name = vampire.getGameProfile().getName();
    server
        .getCommandManager()
        .executeWithPrefix(source, "nightborn player " + name + " skills vampire points 4");
    context.assertEquals(
        SkillAttachment.get(vampire, SkillTree.VAMPIRE).earned(), 4, "points are set");
    SkillShop.buy(vampire, THICK_BLOOD);
    server
        .getCommandManager()
        .executeWithPrefix(source, "nightborn player " + name + " skills vampire points 0");
    context.assertEquals(
        SkillAttachment.get(vampire, SkillTree.VAMPIRE).earned(),
        4,
        "points below what was spent are refused");
    SkillShop.buy(vampire, NOBLE);
    server
        .getCommandManager()
        .executeWithPrefix(source, "nightborn player " + name + " skills vampire reset");
    final TreeProgress after = SkillAttachment.get(vampire, SkillTree.VAMPIRE);
    context.assertTrue(after.bought().isEmpty(), "skills are refunded");
    context.assertTrue(after.lines().isEmpty(), "bloodlines are reset");
    context.assertEquals(after.free(), 4, "every spent point comes back");
    context.assertTrue(
        vampire
                .getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)
                .getModifier(Identifier.of("nightborn", "skill/nightborn/core/thick_blood/0/0"))
            == null,
        "a refunded skill stops applying");
    TestPlayers.finish(context, vampire);
  }

  private static <E extends MobEntity> E still(final E mob) {
    mob.setAiDisabled(true);
    return mob;
  }

  private static void hold(
      final TestContext context, final ServerPlayerEntity vampire, final LivingEntity victim) {
    vampire.setSneaking(true);
    UseEntityCallback.EVENT
        .invoker()
        .interact(vampire, context.getWorld(), Hand.MAIN_HAND, victim, null);
  }
}
