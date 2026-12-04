package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FinishersTest {

  private static List<Identifier> slots(final String ids) {
    return Arrays.stream(ids.split(" ")).map(id -> Identifier.of("nightborn", id)).toList();
  }

  @ParameterizedTest(name = "{0}, holding {1}, wants {2} -> {3}")
  @CsvSource({
    "sword sword stake, 0, stake, 2",
    "stake sword sword, 0, stake, -1",
    "stake sword sword, 0, sword, 1",
    "sword sword, 0, stake, -1",
    "sword air stake, 2, sword, 0"
  })
  @DisplayName("the fighter takes up the wanted one from its pack, or keeps what it holds")
  void slot(final String ids, final int selected, final String wanted, final int slot) {
    assertEquals(
        slot < 0 ? OptionalInt.empty() : OptionalInt.of(slot),
        Finishers.slot(slots(ids), selected, Identifier.of("nightborn", wanted)));
  }
}
