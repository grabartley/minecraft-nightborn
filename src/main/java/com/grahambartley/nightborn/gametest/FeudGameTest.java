package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.age.Ageing;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.config.AgeSettings;
import com.grahambartley.nightborn.config.SkillSettings;
import com.grahambartley.nightborn.faction.FeudScale;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.rank.RankBody;
import com.grahambartley.nightborn.rank.Ranking;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.SkillAttributes;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.TreeProgress;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class FeudGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final String SETTINGS = "feud-settings";
  static final List<String> STAGES = List.of("fledgling", "adult", "elder", "ancient");
  static final float BLOW = 10.0F;

  @AfterBatch(batchId = SETTINGS)
  public void restoreBodies(final ServerWorld world) {
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current()
            .with(AgeSettings.VAMPIRE_HEALTH, AgeSettings.VAMPIRE_HEALTH.defaultValue())
            .with(SkillSettings.HUNTER_HEALTH, SkillSettings.HUNTER_HEALTH.defaultValue()));
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void aVampirePlayerAndAVampireMobOfEachStageShareHealthAndBareHands(
      final TestContext context) {
    final ServerPlayerEntity[] players = new ServerPlayerEntity[STAGES.size()];
    final VampireEntity[] mobs = new VampireEntity[STAGES.size()];
    for (int stage = 0; stage < STAGES.size(); stage++) {
      players[stage] = TestPlayers.vampire(context, new BlockPos(1 + stage, 2, 1));
      mobs[stage] = staged(context, new BlockPos(1 + stage, 2, 6), STAGES.get(stage));
    }
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          for (int stage = 0; stage < STAGES.size(); stage++) {
            BloodAttachment.set(players[stage], 20);
            Ageing.setRank(players[stage], stage);
          }
        });
    context.runAtTick(
        TestPlayers.READY + 5,
        () -> {
          for (int stage = 0; stage < STAGES.size(); stage++) {
            final String name = STAGES.get(stage);
            context.assertEquals(
                players[stage].getMaxHealth(), mobs[stage].getMaxHealth(), name + " health");
            context.assertEquals(
                (float) players[stage].getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
                (float) mobs[stage].getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
                name + " bare hands");
          }
          context.assertEquals(mobs[0].getMaxHealth(), 40.0F, "a fledgling has 40 health");
          context.assertEquals(mobs[3].getMaxHealth(), 78.0F, "an ancient has 78");
          TestPlayers.finish(context, players);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void aHunterPlayerAndAHunterMobOfEachRankShareHealthAndBlows(final TestContext context) {
    final int ranks = 4;
    final ServerPlayerEntity[] players = new ServerPlayerEntity[ranks];
    final HunterEntity[] mobs = new HunterEntity[ranks];
    for (int rank = 0; rank < ranks; rank++) {
      players[rank] = TestPlayers.hunter(context, new BlockPos(1 + rank, 2, 1));
      mobs[rank] = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(1 + rank, 2, 6));
      mobs[rank].setAiDisabled(true);
      TestHunters.ranked(context, mobs[rank], rank);
      RankBody.apply(mobs[rank], ServerConfigService.current().skills());
    }
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          for (int rank = 0; rank < ranks; rank++) {
            Ranking.setRank(players[rank], rank);
            RankBody.apply(players[rank], ServerConfigService.current().skills());
            mobs[rank].equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
          }
        });
    context.runAtTick(
        TestPlayers.READY + 5,
        () -> {
          for (int rank = 0; rank < ranks; rank++) {
            context.assertEquals(
                players[rank].getMaxHealth(),
                mobs[rank].getMaxHealth(),
                "rank " + rank + " health");
            context.assertEquals(
                (float) players[rank].getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
                (float) mobs[rank].getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
                "rank " + rank + " empty hand");
          }
          context.assertEquals(mobs[0].getMaxHealth(), 22.0F, "an Initiate has 22 health");
          TestPlayers.finish(context, players);
        });
  }

  @GameTest(templateName = ARENA, batchId = SETTINGS, tickLimit = TestPlayers.READY + 20)
  public void changingTheBodySettingsChangesPlayersAndMobsTogether(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 1));
    final VampireEntity fledgling = staged(context, new BlockPos(1, 2, 6), "fledgling");
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(5, 2, 1));
    final HunterEntity initiate = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(5, 2, 6));
    initiate.setAiDisabled(true);
    TestHunters.ranked(context, initiate, 0);
    context.runAtTick(
        TestPlayers.READY,
        () ->
            ServerConfigService.update(
                context.getWorld().getServer(),
                ServerConfigService.current()
                    .with(AgeSettings.VAMPIRE_HEALTH, 50)
                    .with(SkillSettings.HUNTER_HEALTH, 30)));
    context.runAtTick(
        TestPlayers.READY + 15,
        () -> {
          context.assertEquals(vampire.getMaxHealth(), 50.0F, "the vampire player follows");
          context.assertEquals(fledgling.getMaxHealth(), 50.0F, "and so does the vampire mob");
          context.assertEquals(hunter.getMaxHealth(), 30.0F, "the hunter player follows");
          context.assertEquals(initiate.getMaxHealth(), 30.0F, "and so does the hunter mob");
          TestPlayers.finish(context, vampire, hunter);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 10)
  public void onlyBlowsAcrossTheFeudAreScaled(final TestContext context) {
    final ServerPlayerEntity human = TestPlayers.human(context, new BlockPos(1, 2, 1));
    final VampireEntity vampire = staged(context, new BlockPos(3, 2, 3), "adult");
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(5, 2, 3));
    hunter.setAiDisabled(true);
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, new BlockPos(3, 2, 6));
    villager.setAiDisabled(true);
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, new BlockPos(5, 2, 6));
    zombie.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          context.assertEquals(
              FeudScale.scale(vampire, hunter.getDamageSources().mobAttack(hunter), BLOW),
              2.0F,
              "a hunter's blow on a vampire keeps a fifth");
          context.assertEquals(
              FeudScale.scale(human, vampire.getDamageSources().mobAttack(vampire), BLOW),
              2.2F,
              "a vampire's blow on a human keeps 22 in a hundred");
          context.assertEquals(
              FeudScale.scale(villager, vampire.getDamageSources().mobAttack(vampire), BLOW),
              BLOW,
              "a vampire's blow on a villager is whole");
          context.assertEquals(
              FeudScale.scale(zombie, hunter.getDamageSources().mobAttack(hunter), BLOW),
              BLOW,
              "a hunter's blow on a zombie is whole");
          final float before = villager.getHealth();
          villager.damage(vampire.getDamageSources().mobAttack(vampire), 4.0F);
          context.assertEquals(before - villager.getHealth(), 4.0F, "and lands whole");
          TestPlayers.finish(context, human);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 10)
  public void aVampireMobStrikesAHunterBehindACrucifixButCannotFeed(final TestContext context) {
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(3, 2, 3));
    final VampireEntity vampire = staged(context, new BlockPos(4, 2, 3), "adult");
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          hunter.equipStack(EquipmentSlot.OFFHAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
          BloodAttachment.set(vampire, 10);
          hunter.timeUntilRegen = 0;
          final float before = hunter.getHealth();
          vampire.tryAttack(hunter);
          context.assertTrue(hunter.getHealth() < before, "the blow lands through the crucifix");
          context.assertEquals(BloodAttachment.get(vampire), 10, "but the vampire drinks nothing");
          TestPlayers.finish(context, hunter);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = 240)
  public void aVampireRegainsOnlyAfterThreeSecondsUnhurtAndPaysInBlood(final TestContext context) {
    final VampireEntity vampire = staged(context, new BlockPos(2, 2, 3), "ancient");
    final ZombieEntity foe = context.spawnEntity(EntityType.ZOMBIE, new BlockPos(5, 2, 3));
    foe.setAiDisabled(true);
    final float[] hurt = new float[1];
    context.runAtTick(
        5,
        () -> {
          vampire.setTarget(foe);
          BloodAttachment.set(vampire, 20);
          vampire.setHealth(vampire.getMaxHealth() / 2.0F);
          vampire.damage(foe.getDamageSources().mobAttack(foe), 2.0F);
          hurt[0] = vampire.getHealth();
        });
    context.runAtTick(
        55,
        () ->
            context.assertEquals(
                vampire.getHealth(), hurt[0], "nothing mends inside three seconds of a blow"));
    context.runAtTick(
        200,
        () -> {
          context.assertTrue(
              vampire.getHealth() >= hurt[0] + 6.0F, "a health a second once left alone");
          context.assertTrue(BloodAttachment.get(vampire) < 20, "paid for in blood");
          context.complete();
        });
  }

  private static VampireEntity staged(
      final TestContext context, final BlockPos pos, final String stage) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, pos);
    vampire.setAiDisabled(true);
    vampire.becomeStage(Identifier.of(Nightborn.MOD_ID, stage));
    SkillAttachment.set(vampire, SkillTree.VAMPIRE, TreeProgress.EMPTY);
    SkillAttributes.apply(vampire);
    BloodAttachment.set(vampire, 20);
    vampire.setHealth(vampire.getMaxHealth());
    return vampire;
  }
}
