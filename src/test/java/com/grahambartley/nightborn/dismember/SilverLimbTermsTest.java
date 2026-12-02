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

  @ParameterizedTest(name = "{0}: tick {1}")
  @CsvSource({
    "limb_fit_arm, 16",
    "limb_fit_leg, 19",
    "limb_take_off_arm, 18",
    "limb_take_off_leg, 20",
    "limb_fitted, 20",
    "limb_fit_other, 0",
    "unknown, 0"
  })
  @DisplayName("each moment lands on its own tick, and one with no timing lands at once")
  void landTick(final String timing, final int tick) {
    assertEquals(tick, SilverLimbTerms.DEFAULT.landTick(timing));
  }
}
