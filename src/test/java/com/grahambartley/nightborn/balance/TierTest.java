package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TierTest {

  @ParameterizedTest(name = "{0} is tier {1} named {2}")
  @CsvSource({
    "nightborn:fledgling, 0, fledgling",
    "nightborn:ancient, 3, ancient",
    "nightborn:initiate, 0, initiate",
    "nightborn:veteran, 2, veteran",
    "nightborn:lord, -1, lord"
  })
  void tiers(final String id, final int tier, final String name) {
    assertEquals(tier, Tier.of(Optional.of(id)).orElse(-1));
    assertEquals(name, Tier.name(id));
  }

  @ParameterizedTest(name = "tier {0} is {1} and {2}")
  @CsvSource({
    "0, nightborn:fledgling, nightborn:initiate",
    "1, nightborn:adult, nightborn:hunter",
    "3, nightborn:ancient, nightborn:master"
  })
  void pairs(final int tier, final String stage, final String rank) {
    assertEquals(stage, Tier.stage(tier));
    assertEquals(rank, Tier.rank(tier));
    assertEquals(-1, Tier.of(Optional.empty()).orElse(-1));
  }
}
