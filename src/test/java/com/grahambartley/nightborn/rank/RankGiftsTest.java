package com.grahambartley.nightborn.rank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.config.SkillSettings;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RankGiftsTest {

  static SkillSettings settings(final int health, final int percent, final int damageTenths) {
    return new SkillSettings(
        100, 3, 5, 100, 300, 200, 10, 500, 5, 20, 45, health, percent, damageTenths, 3);
  }

  @ParameterizedTest(name = "rank {0}, base {1}, {2}%, {3} tenths -> {4} health, {5} damage")
  @CsvSource({
    "0, 22, 15, 12, 22.0, 0.0",
    "1, 22, 15, 12, 25.0, 1.2",
    "2, 22, 15, 12, 29.0, 2.4",
    "3, 22, 15, 12, 33.0, 3.6",
    "3, 22, 0, 0, 22.0, 0.0",
    "-1, 22, 15, 12, 22.0, 0.0",
    "2, 40, 50, 5, 90.0, 1.0"
  })
  @DisplayName("each rank grows a hunter's health by a share and adds damage against vampires")
  void perRank(
      final int rank,
      final int health,
      final int percent,
      final int tenths,
      final double expectedHealth,
      final float expectedDamage) {
    final RankGifts gifts = RankGifts.of(rank, settings(health, percent, tenths));
    assertEquals(expectedHealth, gifts.health());
    assertEquals(expectedDamage, gifts.against(true), 0.0001F);
  }

  @ParameterizedTest(name = "rank {0} -> {1} health, {2} damage")
  @CsvSource({"0, 22, 0.0", "1, 26, 1.0", "2, 30, 2.0", "3, 35, 3.0"})
  @DisplayName("the shipped settings give each rank its health and damage against vampires")
  void shipped(final int rank, final double health, final float damage) {
    final RankGifts gifts = RankGifts.of(rank, NightbornConfig.DEFAULTS.skills());
    assertEquals(health, gifts.health());
    assertEquals(damage, gifts.against(true), 0.0001F);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0", "1", "3"})
  @DisplayName("a rank adds nothing against anyone but a vampire")
  void nothingAgainstOthers(final int rank) {
    assertEquals(0.0F, RankGifts.of(rank, settings(22, 15, 12)).against(false));
  }

  @ParameterizedTest(name = "target {0}, base {1}, hunter {2} -> {3}")
  @CsvSource({
    "22, 20, true, 2",
    "33, 20, true, 13",
    "22, 40, true, -18",
    "22, 20, false, 0",
    "33, 20, false, 0"
  })
  @DisplayName("the modifier lands a hunter on the target, and anyone who is no hunter gets none")
  void modifier(
      final double target, final double base, final boolean hunter, final double modifier) {
    assertEquals(modifier, new RankGifts(target, 0.0F).healthModifier(base, hunter));
  }
}
