package com.grahambartley.nightborn.house.duel;

import com.grahambartley.nightborn.challenge.Deed;
import com.grahambartley.nightborn.challenge.DeedKinds;
import com.grahambartley.nightborn.challenge.Deeds;
import com.grahambartley.nightborn.duel.ChallengeRules;
import com.grahambartley.nightborn.duel.Duel;
import com.grahambartley.nightborn.duel.DuelStake;
import com.grahambartley.nightborn.duel.Duels;
import com.grahambartley.nightborn.house.House;
import com.grahambartley.nightborn.house.HouseSuccession;
import com.grahambartley.nightborn.house.Houses;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

public record HouseStake(UUID lord) implements DuelStake {

  static final String WON = "nightborn.house.duel.won";
  static final String LOST = "nightborn.house.duel.lost";
  static final String HELD = "nightborn.house.duel.held";
  static final String REPELLED = "nightborn.house.duel.repelled";

  @Override
  public boolean open(final MinecraftServer server) {
    return Houses.get(server)
        .ledBy(lord)
        .flatMap(house -> house.challenges().pending())
        .isPresent();
  }

  @Override
  public void settle(final MinecraftServer server, final Duel duel, final UUID loser) {
    final Houses houses = Houses.get(server);
    final Optional<House> house = houses.ledBy(duel.defender());
    if (house.isEmpty()) {
      return;
    }
    final UUID winner = duel.foe(loser).orElse(duel.defender());
    if (loser.equals(duel.defender())) {
      HouseSuccession.pass(server, house.get(), house.get().ledBy(duel.challenger(), true), WON);
      Deeds.record(server, Optional.of(duel.challenger()), Deed.of(DeedKinds.HOUSE_WON));
      Duels.tell(server, loser, Text.translatable(LOST));
      return;
    }
    final long until =
        ChallengeRules.barredUntil(
            Duels.night(server), ServerConfigService.current().houses().repeatNights());
    houses.put(house.get().withChallenges(house.get().challenges().lost(duel.challenger(), until)));
    Duels.tell(server, winner, Text.translatable(HELD));
    Duels.tell(server, loser, Text.translatable(REPELLED));
  }
}
