package com.grahambartley.nightborn.coffin.duel;

import com.grahambartley.nightborn.coffin.CoffinOwnersState;
import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.ChallengeRules;
import com.grahambartley.nightborn.duel.Challenges;
import com.grahambartley.nightborn.duel.Duels;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.wheel.CommandWheel;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;

public final class CoffinDuels {

  private CoffinDuels() {}

  public static void register() {
    CommandWheel.subject(PlayerEntity.class, SkillTree.VAMPIRE).add(new CoffinChallengeAction());
    CommandWheel.bareHand(PlayerEntity.class);
    Duels.onReview(CoffinDuels::review);
  }

  public static void noLongerVampire(final MinecraftServer server, final UUID player) {
    CoffinChallenges.get(server).forget(player);
  }

  private static void review(final MinecraftServer server) {
    final CoffinChallenges challenges = CoffinChallenges.get(server);
    final long night = Duels.night(server);
    for (final Map.Entry<UUID, Challenges> entry : challenges.all().entrySet()) {
      final UUID owner = entry.getKey();
      final Challenges pruned = entry.getValue().pruned(night);
      final boolean ownsCoffin = CoffinOwnersState.get(server).coffinOf(owner).isPresent();
      final Challenges kept =
          pruned
                  .pending()
                  .filter(
                      challenge ->
                          CoffinChallengeRules.lapses(
                              ownsCoffin,
                              challenge,
                              night,
                              ServerConfigService.current().duels().answerNights()))
                  .isPresent()
              ? pruned.settled()
              : pruned;
      challenges.put(owner, kept);
      kept.pending().ifPresent(challenge -> answer(server, owner, challenge, challenges));
    }
  }

  private static void answer(
      final MinecraftServer server,
      final UUID owner,
      final Challenge challenge,
      final CoffinChallenges challenges) {
    final CoffinStake stake = new CoffinStake(owner);
    final Optional<ChallengeRules.Review> review = Duels.answer(server, owner, challenge, stake);
    review
        .map(ChallengeRules.Review::challenge)
        .filter(next -> !next.equals(challenge))
        .ifPresent(next -> challenges.put(owner, challenges.of(owner).declared(next)));
    if (CoffinChallengeRules.handsOver(
        review.map(ChallengeRules.Review::outcome),
        Duels.ready(server.getPlayerManager().getPlayer(challenge.challenger())))) {
      stake.forfeit(server, challenge.challenger());
    }
  }
}
