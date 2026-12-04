package com.grahambartley.nightborn.coffin.duel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoffinChallengeActionTest {

  @ParameterizedTest(name = "{0} shows {1} as {2}")
  @CsvSource({
    "nightborn:coffin_challenge, nightborn:wheel/challenge, nightborn.coffin.wheel.challenge"
  })
  @DisplayName("a challenge for a coffin has its own action beside the house challenge")
  void wheel(final String id, final String icon, final String label) {
    assertEquals(id, CoffinChallengeAction.ID.toString());
    assertEquals(icon, CoffinChallengeAction.ICON.toString());
    assertEquals(label, CoffinChallengeAction.LABEL);
  }
}
