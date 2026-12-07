package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.nightborn.skill.PowerBar;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class DefaultKeysTest {

  private static List<Integer> vanilla;

  @BeforeAll
  static void vanillaDefaults(@TempDir final Path directory) {
    vanilla =
        Arrays.stream(new GameOptions(null, directory.toFile()).allKeys)
            .map(KeyBinding::getDefaultKey)
            .map(key -> key.getCode())
            .toList();
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(DefaultKeys.class)
  @DisplayName("no other Nightborn key starts on the same key")
  void unique(final DefaultKeys key) {
    assertEquals(
        List.of(key),
        Arrays.stream(DefaultKeys.values()).filter(other -> other.code() == key.code()).toList());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(DefaultKeys.class)
  @DisplayName("no vanilla key starts on the same key")
  void clearOfVanilla(final DefaultKeys key) {
    assertFalse(vanilla.contains(key.code()));
  }

  @ParameterizedTest(name = "slot {0} -> {1}")
  @CsvSource({"0, POWER_1", "1, POWER_2", "2, POWER_3", "3, POWER_4", "4, POWER_5"})
  @DisplayName("each power slot has its own key")
  void power(final int slot, final DefaultKeys key) {
    assertEquals(key, DefaultKeys.power(slot));
  }

  @Test
  @DisplayName("there is a key for every slot on the power bar and each is its own")
  void everySlot() {
    assertEquals(
        PowerBar.SLOTS,
        IntStream.range(0, PowerBar.SLOTS).mapToObj(DefaultKeys::power).distinct().count());
  }
}
