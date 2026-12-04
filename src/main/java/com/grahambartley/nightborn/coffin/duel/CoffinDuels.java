package com.grahambartley.nightborn.coffin.duel;

import com.grahambartley.nightborn.coffin.CoffinOwnersState;
import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.ChallengeRules;
import com.grahambartley.nightborn.duel.Challenges;
import com.grahambartley.nightborn.duel.Duels;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.wheel.CommandWheel;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;

public final class CoffinDuels {

  private CoffinDuels() {}

  public static void register() {
    CommandWheel.subject(PlayerEntity.class, SkillTree.VAMPIRE).add(new CoffinChallengeAction());
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % Duels.REVIEW_TICKS == 0) {
            review(server);
          }
        });
  }

  private static void review(final MinecraftServer server) {
    final CoffinChallenges challenges = CoffinChallenges.get(server);
    for (final Map.Entry<UUID, Challenges> entry : challenges.all().entrySet()) {
      entry
          .getValue()
          .pending()
          .ifPresent(challenge -> answer(server, entry.getKey(), challenge, challenges));
    }
  }

  private static void answer(
      final MinecraftServer server,
      final UUID owner,
      final Challenge challenge,
      final CoffinChallenges challenges) {
    if (!CoffinChallengeRules.stands(
        CoffinOwnersState.get(server).coffinOf(owner).isPresent(), owner, challenge.challenger())) {
      challenges.put(owner, challenges.of(owner).settled());
      return;
    }
    final CoffinStake stake = new CoffinStake(owner);
    final Optional<ChallengeRules.Review> review = Duels.answer(server, owner, challenge, stake);
    review
        .map(ChallengeRules.Review::challenge)
        .filter(next -> !next.equals(challenge))
        .ifPresent(next -> challenges.put(owner, challenges.of(owner).declared(next)));
    if (CoffinChallengeRules.handsOver(
        review.map(ChallengeRules.Review::outcome),
        server.getPlayerManager().getPlayer(challenge.challenger()) != null)) {
      stake.forfeit(server, challenge.challenger());
    }
  }
}
