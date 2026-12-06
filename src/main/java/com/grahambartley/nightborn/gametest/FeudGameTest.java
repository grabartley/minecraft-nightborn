package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.age.Ageing;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.config.AgeSettings;
import com.grahambartley.nightborn.config.CombatSettings;
import com.grahambartley.nightborn.config.MobSettings;
import com.grahambartley.nightborn.config.SkillSettings;
import com.grahambartley.nightborn.faction.FeudScale;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.guild.GuildMasterEntity;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.inquisitor.GrandInquisitorEntity;
import com.grahambartley.nightborn.inquisitor.InquisitorMobs;
import com.grahambartley.nightborn.mob.EldestEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.VampireLordEntity;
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
import net.minecraft.util.Hand;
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
            .with(SkillSettings.HUNTER_HEALTH, SkillSettings.HUNTER_HEALTH.defaultValue())
            .with(
                CombatSettings.FEUD_DAMAGE_TO_VAMPIRES,
                CombatSettings.FEUD_DAMAGE_TO_VAMPIRES.defaultValue())
            .with(
                CombatSettings.FEUD_DAMAGE_TO_HUNTERS,
                CombatSettings.FEUD_DAMAGE_TO_HUNTERS.defaultValue())
            .with(MobSettings.LORD_HEALTH, MobSettings.LORD_HEALTH.defaultValue())
            .with(MobSettings.LORD_DAMAGE, MobSettings.LORD_DAMAGE.defaultValue())
            .with(MobSettings.GUILD_MASTER_HEALTH, MobSettings.GUILD_MASTER_HEALTH.defaultValue()));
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
          context.assertEquals(mobs[0].getMaxHealth(), 60.0F, "a fledgling has 60 health");
          context.assertEquals(mobs[3].getMaxHealth(), 94.0F, "an ancient has 94");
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
              3.3F,
              "a hunter's blow on a vampire keeps 33 in a hundred");
          context.assertEquals(
              FeudScale.scale(human, vampire.getDamageSources().mobAttack(vampire), BLOW),
              2.0F,
              "a vampire's blow on a human keeps 20 in a hundred");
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

  @GameTest(templateName = ARENA, batchId = SETTINGS, tickLimit = 40)
  public void theLordAndTheGuildMasterTakeTheirBodiesFromTheSettings(final TestContext context) {
    final VampireLordEntity lord =
        context.spawnEntity(NightbornMobs.VAMPIRE_LORD, new BlockPos(2, 2, 4));
    lord.setAiDisabled(true);
    lord.becomeStage(VampireLordEntity.STAGE);
    final GuildMasterEntity master =
        context.spawnEntity(GuildMobs.GUILD_MASTER, new BlockPos(6, 2, 4));
    master.setAiDisabled(true);
    context.runAtTick(
        5,
        () -> {
          BloodAttachment.set(lord, 20);
          SkillAttachment.set(lord, SkillTree.VAMPIRE, TreeProgress.EMPTY);
          SkillAttributes.apply(lord);
          SkillAttachment.set(master, SkillTree.HUNTER, TreeProgress.EMPTY);
          SkillAttributes.apply(master);
        });
    context.runAtTick(
        12,
        () -> {
          context.assertEquals(lord.getMaxHealth(), 195.0F, "the lord has 195 health");
          context.assertEquals(
              (float) lord.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              14.0F,
              "the lord strikes for 14");
          context.assertEquals(master.getMaxHealth(), 50.0F, "the Guild Master has 50 health");
          ServerConfigService.update(
              context.getWorld().getServer(),
              ServerConfigService.current()
                  .with(MobSettings.LORD_HEALTH, 150)
                  .with(MobSettings.LORD_DAMAGE, 10)
                  .with(MobSettings.GUILD_MASTER_HEALTH, 40));
        });
    context.runAtTick(
        25,
        () -> {
          context.assertEquals(lord.getMaxHealth(), 150.0F, "the lord follows its health");
          context.assertEquals(
              (float) lord.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              10.0F,
              "the lord's blow follows its damage");
          context.assertEquals(master.getMaxHealth(), 40.0F, "the Guild Master follows its health");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, batchId = SETTINGS, tickLimit = 20)
  public void theEldestAndTheGrandInquisitorGiveAndTakeWholeBlowsAtAnyFeudSetting(
      final TestContext context) {
    final EldestEntity eldest = context.spawnEntity(NightbornMobs.ELDEST, new BlockPos(2, 2, 2));
    eldest.setAiDisabled(true);
    final GrandInquisitorEntity inquisitor =
        context.spawnEntity(InquisitorMobs.GRAND_INQUISITOR, new BlockPos(6, 2, 2));
    inquisitor.setAiDisabled(true);
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(2, 2, 6));
    hunter.setAiDisabled(true);
    final VampireEntity vampire = staged(context, new BlockPos(6, 2, 6), "adult");
    final float[][] blows = new float[2][];
    final int[] feud = {20, 100};
    for (int setting = 0; setting < feud.length; setting++) {
      final int index = setting;
      context.runAtTick(
          1 + setting * 5L,
          () -> {
            ServerConfigService.update(
                context.getWorld().getServer(),
                ServerConfigService.current()
                    .with(CombatSettings.FEUD_DAMAGE_TO_VAMPIRES, feud[index])
                    .with(CombatSettings.FEUD_DAMAGE_TO_HUNTERS, feud[index]));
            blows[index] =
                new float[] {
                  FeudScale.scale(eldest, hunter.getDamageSources().mobAttack(hunter), BLOW),
                  FeudScale.scale(hunter, eldest.getDamageSources().mobAttack(eldest), BLOW),
                  FeudScale.scale(inquisitor, vampire.getDamageSources().mobAttack(vampire), BLOW),
                  FeudScale.scale(
                      vampire, inquisitor.getDamageSources().mobAttack(inquisitor), BLOW)
                };
          });
    }
    context.runAtTick(
        12,
        () -> {
          final String[] names = {
            "a blow on the Eldest",
            "a blow from the Eldest",
            "a blow on the Grand Inquisitor",
            "a blow from the Grand Inquisitor"
          };
          for (int blow = 0; blow < names.length; blow++) {
            context.assertEquals(blows[0][blow], BLOW, names[blow] + " is whole at 20");
            context.assertEquals(blows[1][blow], BLOW, names[blow] + " is whole at 100");
          }
          context.complete();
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

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 10)
  public void aVampireMobStrikesTheHolderOfARaisedCrucifix(final TestContext context) {
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(3, 2, 3));
    final VampireEntity vampire = staged(context, new BlockPos(4, 2, 3), "adult");
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          hunter.equipStack(EquipmentSlot.OFFHAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
          CrucifixRaiseGameTest.raise(context, hunter, Hand.OFF_HAND);
          hunter.timeUntilRegen = 0;
          final float before = hunter.getHealth();
          vampire.tryAttack(hunter);
          context.assertTrue(
              hunter.getHealth() < before, "the blow lands past the raised crucifix");
          TestPlayers.finish(context, hunter);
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
