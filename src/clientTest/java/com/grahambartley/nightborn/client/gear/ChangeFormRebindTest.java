package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.client.util.InputUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChangeFormRebindTest {

  @ParameterizedTest(name = "change form {0} {1}, power 1 {2} {3}: {4}")
  @CsvSource({
    "KEYSYM, 82, KEYSYM, 82, true",
    "KEYSYM, 342, KEYSYM, 82, false",
    "KEYSYM, 82, KEYSYM, 71, false",
    "KEYSYM, 89, KEYSYM, 89, false",
    "KEYSYM, -1, KEYSYM, 82, false",
    "KEYSYM, 82, KEYSYM, -1, false",
    "MOUSE, 2, KEYSYM, 82, false",
    "KEYSYM, 82, MOUSE, 2, false"
  })
  @DisplayName("change form leaves R only when it still shares it with the first power")
  void moves(
      final InputUtil.Type formType,
      final int form,
      final InputUtil.Type powerType,
      final int power,
      final boolean moves) {
    assertEquals(
        moves,
        ChangeFormRebind.moves(formType.createFromCode(form), powerType.createFromCode(power)));
  }
}
