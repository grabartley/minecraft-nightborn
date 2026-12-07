package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.client.util.InputUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChangeFormRebindTest {

  @ParameterizedTest(name = "change form {0}, power 1 {1}: {2}")
  @CsvSource({
    "key.keyboard.r, key.keyboard.r, true",
    "key.keyboard.left.alt, key.keyboard.r, false",
    "key.keyboard.r, key.keyboard.g, false",
    "key.keyboard.y, key.keyboard.y, false",
    "key.keyboard.unknown, key.keyboard.r, false",
    "key.keyboard.r, key.keyboard.unknown, false",
    "key.mouse.middle, key.keyboard.r, false",
    "key.keyboard.r, key.mouse.middle, false"
  })
  @DisplayName("change form leaves R only when it still shares it with the first power")
  void moves(final String form, final String power, final boolean moves) {
    assertEquals(
        moves,
        ChangeFormRebind.moves(
            InputUtil.fromTranslationKey(form), InputUtil.fromTranslationKey(power)));
  }
}
