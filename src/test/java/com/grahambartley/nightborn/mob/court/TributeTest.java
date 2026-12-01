package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TributeTest {

  @ParameterizedTest(name = "ordered out {0}, out {1}: carries {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("only a housemate its head sent out brings blood home, and only from that outing")
  void carries(final boolean ordered, final boolean out, final boolean carries) {
    assertEquals(carries, Tribute.carries(ordered, out));
  }

  @ParameterizedTest(name = "carrying {0}, out {1}, at home {2}: brings {3}")
  @CsvSource({
    "true, false, true, true",
    "true, true, true, false",
    "true, false, false, false",
    "false, false, true, false"
  })
  @DisplayName("a housemate brings its blood to the head once it is back home")
  void brings(
      final boolean carrying, final boolean out, final boolean atHome, final boolean brings) {
    assertEquals(brings, Tribute.brings(carrying, out, atHome));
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

  @ParameterizedTest(name = "{0} blocks within {1}: reaches {2}")
  @CsvSource({"1.5, 2.0, true", "2.0, 2.0, true", "2.5, 2.0, false"})
  @DisplayName("blood is handed over only once the housemate stands within reach of the head")
  void reaches(final double distance, final double reach, final boolean reaches) {
    assertEquals(reaches, Tribute.reaches(distance * distance, reach));
  }
}
