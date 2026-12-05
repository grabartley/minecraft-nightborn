package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.coffin.CoffinOwnership;
import com.grahambartley.nightborn.coffin.duel.CoffinChallengeAction;
import com.grahambartley.nightborn.coffin.duel.CoffinChallenges;
import com.grahambartley.nightborn.config.DuelSettings;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.Challenges;
import com.grahambartley.nightborn.duel.Duels;
import com.grahambartley.nightborn.house.Houses;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.wheel.CommandWheel;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class CoffinDuelGameTest implements FabricGameTest {

  static final int DUEL_TICKS = 40;
  static final String BATCH = "coffin-duel";
  static final int CIRCLE_RADIUS = 10;

  @BeforeBatch(batchId = BATCH)
  public void widenTheCircle(final ServerWorld world) {
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current().with(DuelSettings.DUEL_RADIUS, CIRCLE_RADIUS));
  }

  @AfterBatch(batchId = BATCH)
  public void restoreTheCircle(final ServerWorld world) {
    ServerConfigService.update(
        world.getServer(),
        ServerConfigService.current()
            .with(DuelSettings.DUEL_RADIUS, DuelSettings.DUEL_RADIUS.defaultValue()));
  }

  @GameTest(
      templateName = CoffinStage.YARD,
      batchId = BATCH,
      tickLimit = TestPlayers.READY + DUEL_TICKS + 20)
  public void anOwnerDownedInTheDuelLosesTheirCoffinToTheChallenger(final TestContext context) {
    final BlockPos head = CoffinStage.coffin(context, new BlockPos(5, 2, 6), Direction.EAST);
    final BlockPos held = CoffinStage.coffin(context, new BlockPos(1, 2, 6), Direction.EAST);
    final ServerPlayerEntity owner = TestPlayers.vampire(context, new BlockPos(4, 2, 4));
    final ServerPlayerEntity challenger = TestPlayers.vampire(context, new BlockPos(2, 2, 4));
    final MinecraftServer server = context.getWorld().getServer();
    final boolean pvp = server.isPvpEnabled();
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          server.setPvpEnabled(false);
          CoffinOwnership.claim(context.getWorld(), context.getAbsolutePos(head), owner.getUuid());
          owner.setSpawnPoint(
              context.getWorld().getRegistryKey(),
              context.getAbsolutePos(head),
              0.0F,
              false,
              false);
          CoffinOwnership.claim(
              context.getWorld(), context.getAbsolutePos(held), challenger.getUuid());
          CoffinChallenges.get(server)
              .put(
                  owner.getUuid(),
                  Challenges.NONE.declared(
                      Challenge.declared(challenger.getUuid(), Duels.night(server))));
        });
    context.runAtTick(
        TestPlayers.READY + DUEL_TICKS,
        () -> {
          context.assertTrue(
              Duels.of(owner.getUuid()).isPresent(), "the duel begins when both stand together");
          context.assertEquals(
              Duels.of(owner.getUuid()).orElseThrow().arena().radius(),
              CIRCLE_RADIUS,
              "the circle takes its radius from the duel settings");
          owner.damage(
              context.getWorld().getDamageSources().playerAttack(challenger), Float.MAX_VALUE);
          context.assertTrue(owner.isAlive(), "the loser is not ended");
          context.assertTrue(Downed.state(owner) == null, "the loser gets up at once");
          context.assertEquals(
              CoffinOwnership.owner(context.getWorld(), context.getAbsolutePos(head)),
              Optional.of(challenger.getUuid()),
              "the challenger is assigned the coffin");
          context.assertEquals(
              CoffinOwnership.owner(context.getWorld(), context.getAbsolutePos(held)),
              Optional.empty(),
              "the challenger gives up the coffin they held before");
          context.assertEquals(
              challenger.getSpawnPointPosition(),
              context.getAbsolutePos(head),
              "the challenger respawns at the coffin");
          context.assertTrue(
              owner.getSpawnPointPosition() == null, "the owner no longer respawns there");
          context.assertTrue(
              CoffinChallenges.get(server).of(owner.getUuid()).pending().isEmpty(),
              "the challenge is settled");
          context.assertTrue(Duels.of(owner.getUuid()).isEmpty(), "the circle opens");
          server.setPvpEnabled(pvp);
          TestPlayers.finish(context, owner, challenger);
        });
  }

  @GameTest(templateName = CoffinStage.YARD, tickLimit = TestPlayers.READY + 20)
  public void aHouselessVampireUsingACoffinOwnerBareHandedIsOfferedTheChallenge(
      final TestContext context) {
    final BlockPos head = CoffinStage.coffin(context, new BlockPos(5, 2, 6), Direction.EAST);
    final ServerPlayerEntity owner = TestPlayers.vampire(context, new BlockPos(4, 2, 4));
    final ServerPlayerEntity challenger = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          CoffinOwnership.claim(context.getWorld(), context.getAbsolutePos(head), owner.getUuid());
          final Houses houses = Houses.get(context.getWorld().getServer());
          context.assertTrue(
              houses.of(challenger.getUuid()).isEmpty() && houses.of(owner.getUuid()).isEmpty(),
              "neither vampire belongs to a house");
          challenger.setSneaking(false);
          challenger.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
          context.assertEquals(
              WheelUse.use(challenger, owner), ActionResult.SUCCESS, "the use opens the wheel");
          context.assertTrue(
              WheelUse.offers(challenger, owner, CoffinChallengeAction.ID),
              "the wheel offers the coffin challenge");
          CommandWheel.close(challenger, owner.getId());
          TestPlayers.finish(context, owner, challenger);
        });
  }
}
