package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.faction.GuildMembership;
import com.grahambartley.nightborn.guild.GuildDefenceGoal;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireBatEntity;
import com.grahambartley.nightborn.mob.VampireEntity;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class GuildDefenceGameTest implements FabricGameTest {

  private static final String ARENA = GuildMasterFightGameTest.ARENA;
  private static final int GOAL_TRIES = GuildMasterFightGameTest.GOAL_TRIES;
  private static final int SELECTOR_TICKS = 40;

  private static ServerPlayerEntity swornPlayer(final TestContext context, final BlockPos at) {
    final ServerPlayerEntity player = TestPlayers.human(context, at);
    GuildMembership.swear(player);
    return player;
  }

  private static <T extends MobEntity> T still(final T mob) {
    mob.setAiDisabled(true);
    return mob;
  }

  private static void assertDefends(
      final TestContext context, final HunterEntity hunter, final MobEntity threat) {
    final GuildDefenceGoal defence = new GuildDefenceGoal(hunter);
    context.assertTrue(
        IntStream.range(0, GOAL_TRIES).anyMatch(attempt -> defence.canStart()),
        "the hunter's defence goal finds a threat");
    defence.start();
    context.assertTrue(hunter.getTarget() == threat, "and the hunter goes for it");
  }

  @GameTest(templateName = ARENA, batchId = "guild-defence-bat", tickLimit = TestPlayers.READY + 5)
  public void aHunterTakesAVampireBatThatIsAfterASwornPlayer(final TestContext context) {
    final ServerPlayerEntity player = swornPlayer(context, new BlockPos(4, 2, 4));
    final HunterEntity hunter = still(context.spawnEntity(GuildMobs.HUNTER, new BlockPos(3, 2, 4)));
    final VampireBatEntity bat =
        still(context.spawnEntity(NightbornMobs.VAMPIRE_BAT, new BlockPos(6, 3, 6)));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          bat.setTarget(player);
          assertDefends(context, hunter, bat);
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = ARENA, batchId = "guild-defence-near", tickLimit = TestPlayers.READY + 5)
  public void aHunterTakesAZombieThatHasNotYetPickedTheSwornPlayerBesideIt(
      final TestContext context) {
    final ServerPlayerEntity player = swornPlayer(context, new BlockPos(8, 2, 4));
    final HunterEntity hunter = still(context.spawnEntity(GuildMobs.HUNTER, new BlockPos(7, 2, 5)));
    final ZombieEntity zombie =
        still(context.spawnEntity(EntityType.ZOMBIE, new BlockPos(0, 2, 4)));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          context.assertTrue(zombie.getTarget() == null, "the zombie has no target yet");
          assertDefends(context, hunter, zombie);
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(
      templateName = ARENA,
      batchId = "guild-defence-vampire-first",
      tickLimit = TestPlayers.READY + SELECTOR_TICKS + 5)
  public void aHunterGoesForAVampireBeforeAZombieAfterASwornPlayer(final TestContext context) {
    final ServerPlayerEntity player = swornPlayer(context, new BlockPos(4, 2, 4));
    final HunterEntity hunter = still(context.spawnEntity(GuildMobs.HUNTER, new BlockPos(3, 2, 4)));
    final ZombieEntity zombie =
        still(context.spawnEntity(EntityType.ZOMBIE, new BlockPos(5, 2, 2)));
    final VampireEntity vampire =
        still(context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(6, 2, 6)));
    context.runAtTick(TestPlayers.READY, () -> zombie.setTarget(player));
    context.runAtTick(
        TestPlayers.READY + 1,
        () -> {
          context.assertTrue(hunter.canTarget(zombie), "the zombie is a threat to the hunter");
          for (int tick = 0; tick < SELECTOR_TICKS; tick++) {
            hunter.targetSelector.tick();
            context.assertTrue(
                hunter.getTarget() == vampire, "the hunter's target is the vampire on every tick");
          }
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(
      templateName = ARENA,
      batchId = "guild-defence-two-blows",
      tickLimit = TestPlayers.READY + 5)
  public void aHunterStillCountsTheFirstOfTwoCreaturesThatHitASwornPlayer(
      final TestContext context) {
    final ServerPlayerEntity player = swornPlayer(context, new BlockPos(4, 2, 4));
    final HunterEntity hunter = still(context.spawnEntity(GuildMobs.HUNTER, new BlockPos(2, 2, 2)));
    final ZombieEntity first = still(context.spawnEntity(EntityType.ZOMBIE, new BlockPos(5, 2, 4)));
    final ZombieEntity second =
        still(context.spawnEntity(EntityType.ZOMBIE, new BlockPos(3, 2, 4)));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          first.tryAttack(player);
          player.timeUntilRegen = 0;
          second.tryAttack(player);
          context.assertTrue(
              player.getAttacker() == second, "the player remembers only the second blow");
          context.assertTrue(first.getTarget() == null, "and neither zombie has a target");
          context.assertTrue(hunter.canTarget(first), "the hunter still takes the first zombie");
          context.assertTrue(hunter.canTarget(second), "and the second");
          TestPlayers.finish(context, player);
        });
  }
}
