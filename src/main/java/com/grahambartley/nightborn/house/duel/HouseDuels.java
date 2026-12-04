package com.grahambartley.nightborn.house.duel;

import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.ChallengeRules;
import com.grahambartley.nightborn.duel.Duels;
import com.grahambartley.nightborn.house.House;
import com.grahambartley.nightborn.house.HouseSuccession;
import com.grahambartley.nightborn.house.Houses;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public final class HouseDuels {

  static final String UNANSWERED = "nightborn.house.duel.unanswered";

  private HouseDuels() {}

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % Duels.REVIEW_TICKS == 0) {
            review(server);
          }
        });
  }

  private static void review(final MinecraftServer server) {
    for (final House house : Houses.get(server).all()) {
      house.challenges().pending().ifPresent(challenge -> answer(server, house, challenge));
    }
  }

  private static void answer(
      final MinecraftServer server, final House house, final Challenge challenge) {
    Duels.answer(server, house.lord(), challenge, new HouseStake(house.lord()))
        .ifPresent(
            review -> {
              if (!review.challenge().equals(challenge)) {
                Houses.get(server)
                    .put(house.withChallenges(house.challenges().declared(review.challenge())));
              }
              if (review.outcome() == ChallengeRules.Outcome.UNANSWERED) {
                HouseSuccession.pass(
                    server, house, house.ledBy(challenge.challenger(), true), UNANSWERED);
              }
            });
  }
}
