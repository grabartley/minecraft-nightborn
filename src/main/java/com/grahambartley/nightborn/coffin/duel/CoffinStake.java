package com.grahambartley.nightborn.coffin.duel;

import com.grahambartley.nightborn.coffin.CoffinOwnership;
import com.grahambartley.nightborn.duel.ChallengeRules;
import com.grahambartley.nightborn.duel.Duel;
import com.grahambartley.nightborn.duel.DuelStake;
import com.grahambartley.nightborn.duel.Duels;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

public record CoffinStake(UUID owner) implements DuelStake {

  static final String WON = "nightborn.coffin.duel.won";
  static final String LOST = "nightborn.coffin.duel.lost";
  static final String HELD = "nightborn.coffin.duel.held";
  static final String REPELLED = "nightborn.coffin.duel.repelled";
  static final String UNANSWERED = "nightborn.coffin.duel.unanswered";
  static final String FORFEIT = "nightborn.coffin.duel.forfeit";

  @Override
  public boolean open(final MinecraftServer server) {
    return CoffinChallenges.get(server).of(owner).pending().isPresent();
  }

  @Override
  public void settle(final MinecraftServer server, final Duel duel, final UUID loser) {
    if (loser.equals(owner)) {
      handOver(server, duel.challenger(), WON, LOST);
      return;
    }
    final CoffinChallenges challenges = CoffinChallenges.get(server);
    final long until =
        ChallengeRules.barredUntil(
            Duels.night(server), ServerConfigService.current().houses().repeatNights());
    challenges.put(owner, challenges.of(owner).lost(loser, until));
    Duels.tell(server, owner, Text.translatable(HELD));
    Duels.tell(server, loser, Text.translatable(REPELLED));
  }

  void forfeit(final MinecraftServer server, final UUID challenger) {
    handOver(server, challenger, UNANSWERED, FORFEIT);
  }

  private void handOver(
      final MinecraftServer server,
      final UUID winner,
      final String toWinner,
      final String toOwner) {
    final CoffinChallenges challenges = CoffinChallenges.get(server);
    challenges.put(owner, challenges.of(owner).settled());
    if (CoffinOwnership.handOver(server, owner, winner).isPresent()) {
      Duels.tell(server, winner, Text.translatable(toWinner));
      Duels.tell(server, owner, Text.translatable(toOwner));
    }
  }
}
