package com.grahambartley.nightborn.blood;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RegainTest {

  @ParameterizedTest(name = "attacked {0}, struck {1}, target {2} -> {3}")
  @CsvSource({
    "true, false, false, true",
    "false, true, false, true",
    "false, false, true, true",
    "false, false, false, false"
  })
  @DisplayName("a vampire is in a fight while it was hit, struck out or has a target")
  void fighting(
      final boolean attacked, final boolean struck, final boolean target, final boolean fighting) {
    assertEquals(fighting, Regain.fighting(attacked, struck, target));
  }

  @ParameterizedTest(name = "may heal {0}, held {1}, blood {2}, unhurt {3} ticks -> {4}")
  @CsvSource({
    "true, false, 10, 60, true",
    "true, false, 10, 59, false",
    "true, false, 0, 600, false",
    "true, true, 10, 600, false",
    "false, false, 10, 600, false",
    "true, false, 1, 61, true"
  })
  @DisplayName(
      "a vampire regains only after three seconds unhurt, with blood left, when not held, downed,"
          + " bleeding or burning")
  void regains(
      final boolean mayHeal,
      final boolean held,
      final int blood,
      final long unhurt,
      final boolean regains) {
    assertEquals(regains, Regain.regains(mayHeal, held, blood, unhurt, 3));
  }

  @ParameterizedTest(name = "regains {0}, missing {1}, owed {2} -> heal {3}, paid {4}, owed {5}")
  @CsvSource({
    "true, 10, 0, 0.05, 0, 0.05",
    "true, 10, 5.98, 0.05, 1, 0.03",
    "true, 0.02, 0, 0.02, 0, 0.02",
    "true, 0, 1, 0, 0, 1",
    "false, 10, 2, 0, 0, 2",
    "true, 10, 11.97, 0.05, 2, 0.02"
  })
  @DisplayName("a vampire regains a health a second and pays a blood for every six it regains")
  void tick(
      final boolean regains,
      final float missing,
      final float owed,
      final float heal,
      final int paid,
      final float left) {
    final Regain regain = Regain.tick(regains, missing, 10, 6, owed);
    assertEquals(heal, regain.heal(), 0.0001F);
    assertEquals(paid, regain.bloodPaid());
    assertEquals(left, regain.owed(), 0.0001F);
  }
}
