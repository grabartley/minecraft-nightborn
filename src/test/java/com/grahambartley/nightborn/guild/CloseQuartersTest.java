package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CloseQuartersTest {

  private static final HunterKit SEEKER =
      new HunterKit(
          Optional.empty(),
          Identifier.of("minecraft", "crossbow"),
          Optional.of(Identifier.of("nightborn", "hunting_knife")),
          Optional.of(Identifier.of("nightborn", "stake_bolt")),
          16,
          Optional.of(Identifier.of("nightborn", "wooden_stake")),
          Optional.empty(),
          Optional.empty(),
          Optional.empty(),
          0,
          4.0,
          6.0);

  @ParameterizedTest(name = "was close {0}, shoots {1}, bolts {2}, at {3}: close {4}")
  @CsvSource({
    "false, true, true, 8.0, false",
    "false, true, true, 5.0, false",
    "false, true, true, 4.0, true",
    "true, true, true, 5.0, true",
    "true, true, true, 6.0, true",
    "true, true, true, 6.5, false",
    "false, true, false, 12.0, true",
    "true, false, true, 1.0, false"
  })
  @DisplayName("a shooter closes inside 4 blocks, stays close until beyond 6, and closes when out")
  void closesAndStandsOff(
      final boolean wasClose,
      final boolean shoots,
      final boolean boltsLeft,
      final double distance,
      final boolean close) {
    assertEquals(close, CloseQuarters.closes(wasClose, shoots, boltsLeft, distance, 4.0, 6.0));
  }

  @ParameterizedTest(name = "steps {0}")
  @CsvSource({"'8,5,3.5,5,6,7', 'FIGHT,FIGHT,CLOSE,CLOSE,CLOSE,FIGHT'", "'3,3', 'CLOSE,FINISH'"})
  @DisplayName("a seeker walks from shooting to the knife and back, and finishing wins")
  void gripsAcrossAFight(final String distances, final String grips) {
    final CloseQuarters quarters = new CloseQuarters();
    final String[] steps = distances.split(",");
    final String[] wanted = grips.split(",");
    for (int i = 0; i < steps.length; i++) {
      final boolean finishing = wanted[i].equals("FINISH");
      assertEquals(
          HunterKit.Grip.valueOf(wanted[i]),
          quarters.grip(SEEKER, true, Double.parseDouble(steps[i]), finishing),
          "step " + i);
    }
  }
}
