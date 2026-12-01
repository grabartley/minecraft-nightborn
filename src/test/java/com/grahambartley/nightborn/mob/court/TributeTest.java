package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TributeTest {

  @ParameterizedTest(name = "sworn {0}, out {1}, leads {2}: carries {3}")
  @CsvSource({
    "false, true, false, true",
    "false, false, false, false",
    "true, true, false, false",
    "false, true, true, false"
  })
  @DisplayName(
      "a housemate that feeds while out brings some home, unless it serves a player or is the head")
  void carries(final boolean sworn, final boolean out, final boolean leads, final boolean carries) {
    assertEquals(carries, Tribute.carries(sworn, out, leads));
  }

  @ParameterizedTest(name = "at home {0}, head here {1}, head hungry {2}: drops {3}")
  @CsvSource({
    "false, false, false, false",
    "true, true, true, false",
    "true, true, false, true",
    "true, false, false, true",
    "false, true, true, false"
  })
  @DisplayName("blood is kept for a hungry head and let go once home finds none")
  void drops(final boolean atHome, final boolean here, final boolean hungry, final boolean drops) {
    assertEquals(drops, Tribute.drops(atHome, here, hungry));
  }

  @ParameterizedTest(name = "giver {0}, head {1}, gift {2}, full {3}: {4} and {5}")
  @CsvSource({
    "18, 4, 6, 20, 12, 10",
    "3, 4, 6, 20, 0, 7",
    "18, 17, 6, 20, 15, 20",
    "18, 20, 6, 20, 18, 20",
    "0, 0, 6, 20, 0, 0"
  })
  @DisplayName("the head is given what the giver has, never more than the gift or than fills him")
  void split(
      final int giver,
      final int head,
      final int gift,
      final int full,
      final int giverAfter,
      final int headAfter) {
    assertEquals(new Tribute.Split(giverAfter, headAfter), Tribute.split(giver, head, gift, full));
  }
}
