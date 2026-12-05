package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.boss.Arena;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.EldestEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireBatEntity;
import com.grahambartley.nightborn.mob.VampireEntity;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class BossKeeperGameTest implements FabricGameTest {

  static final String ARENA = EldestFightGameTest.ARENA;
  static final BlockPos CENTRE = EldestFightGameTest.CENTRE;

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void aHunterOutsideAnyBossFightLeavesAWildVampireBatAlone(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(2, 2, 2));
    hunter.setAiDisabled(true);
    final VampireBatEntity bat =
        context.spawnEntity(NightbornMobs.VAMPIRE_BAT, new BlockPos(4, 3, 4));
    bat.setAiDisabled(true);
    context.assertFalse(hunter.canTarget(bat), "a hunter does not take a wild vampire bat");
    context.assertTrue(
        EldestFightGameTest.seeks(context) != bat, "nor does one looking for a foe pick it");
    context.complete();
  }

  @GameTest(
      templateName = ARENA,
      tickLimit = TestPlayers.READY + EldestFightGameTest.CALL_TICKS + 10)
  public void aVampireFightingTheEldestTakesTheCourtItCalledAsFoes(final TestContext context) {
    final EldestEntity eldest = EldestGameTest.eldest(context);
    eldest.claimArena(new Arena(context.getAbsolutePos(CENTRE), Arena.SMALLEST));
    final ServerPlayerEntity player = TestPlayers.hunter(context, new BlockPos(4, 2, 1));
    final VampireEntity rival = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(1, 2, 1));
    final VampireEntity bystander =
        context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(7, 2, 7));
    rival.setAiDisabled(true);
    bystander.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          eldest.setTarget(player);
          rival.setAttacker(eldest);
          eldest
              .bossFight()
              .counter(eldest, List.of(Identifier.of(Nightborn.MOD_ID, "court_rally")));
        });
    for (int tick = 1; tick <= EldestFightGameTest.CALL_TICKS; tick++) {
      context.runAtTick(TestPlayers.READY + tick, eldest::tickFight);
    }
    context.runAtTick(
        TestPlayers.READY + EldestFightGameTest.CALL_TICKS + 1,
        () -> {
          final List<MobEntity> court = EldestFightGameTest.keepers(context);
          court.forEach(keeper -> keeper.setAiDisabled(true));
          context.assertTrue(!court.isEmpty(), "the Eldest calls its court");
          context.assertTrue(
              court.stream().allMatch(rival::canTarget),
              "a vampire the Eldest struck takes its court as foes");
          context.assertTrue(
              court.stream().noneMatch(bystander::canTarget),
              "a vampire outside the quarrel leaves the court alone");
          TestPlayers.finish(context, player);
        });
  }
}
