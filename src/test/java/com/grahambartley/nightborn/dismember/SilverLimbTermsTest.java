package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SilverLimbTermsTest {

  @ParameterizedTest(name = "sworn {0}: {1} emeralds")
  @CsvSource({"true, 24", "false, 40"})
  @DisplayName("a sworn hunter pays less for a fitting than a human who is not sworn")
  void price(final boolean sworn, final int price) {
    assertEquals(price, SilverLimbTerms.DEFAULT.price(sworn));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "nightborn:initiate, 0",
    "nightborn:hunter, 0",
    "nightborn:veteran, 0.1",
    "nightborn:master, 0.25",
    "'', 0"
  })
  @DisplayName("only the higher ranks muster with a silver limb, and an unranked hunter never does")
  void spawnChance(final String rank, final float chance) {
    assertEquals(
        chance,
        SilverLimbTerms.DEFAULT.spawnChance(
            rank.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(rank))));
  }
}
