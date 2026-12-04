package com.grahambartley.nightborn.familiar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FamiliarHiringTest {

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "HIRE, nightborn:familiar/hired, ",
    "NOT_A_VAMPIRE, , nightborn.familiar.hire.not_a_vampire",
    "NOT_HIREABLE, , nightborn.familiar.hire.not_hireable",
    "BUSY, nightborn:familiar/busy, ",
    "ALREADY_KEEPS_ONE, , nightborn.familiar.hire.already_keeps_one"
  })
  @DisplayName(
      "the villager answers a hire or a busy refusal itself, and every other outcome is told plainly instead")
  void told(final HireRules.Outcome outcome, final String spoken, final String narrated) {
    assertEquals(Optional.ofNullable(spoken).map(Identifier::of), FamiliarHiring.spoken(outcome));
    assertEquals(Optional.ofNullable(narrated), FamiliarHiring.narrated(outcome));
  }
}
