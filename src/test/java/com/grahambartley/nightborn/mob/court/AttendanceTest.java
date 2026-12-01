package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;
import java.util.stream.LongStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AttendanceTest {

  private static final List<UUID> COURT =
      List.of(new UUID(1L, 2L), new UUID(3L, 4L), new UUID(5L, 9L));

  @ParameterizedTest(name = "time {0}, turns of {1}: turn {2}, {3} ticks left")
  @CsvSource({"0, 2400, 0, 2400", "2399, 2400, 0, 1", "2400, 2400, 1, 2400", "-1, 2400, -1, 1"})
  @DisplayName("the night is cut into turns of attendance and each knows how long it has left")
  void turns(final long time, final int ticks, final long turn, final int left) {
    assertEquals(turn, Attendance.turn(time, ticks));
    assertEquals(left, Attendance.ticksLeft(time, ticks));
  }

  @ParameterizedTest(name = "turn {0}")
  @CsvSource({"0", "1", "2", "41", "-5"})
  @DisplayName("exactly one housemate attends the head each turn")
  void oneAttends(final long turn) {
    assertEquals(
        1L, COURT.stream().filter(member -> Attendance.attends(member, COURT, turn)).count());
  }

  @ParameterizedTest(name = "over {0} turns: {1} different attendants")
  @CsvSource({"60, 3", "1, 1"})
  @DisplayName("housemates take turns attending the head")
  void takeTurns(final int turns, final long distinct) {
    assertEquals(
        distinct,
        LongStream.range(0, turns)
            .mapToObj(
                turn ->
                    COURT.stream()
                        .filter(member -> Attendance.attends(member, COURT, turn))
                        .findFirst())
            .distinct()
            .count());
  }

  @ParameterizedTest(name = "turn {0}")
  @CsvSource({"0", "9"})
  @DisplayName("a vampire outside the court never attends")
  void stranger(final long turn) {
    assertEquals(false, Attendance.attends(new UUID(9L, 9L), COURT, turn));
  }

  @ParameterizedTest(name = "head there {0}, arrived {1}, still approaching {2}: stays {3}")
  @CsvSource({
    "true, true, false, true",
    "true, false, true, true",
    "true, false, false, false",
    "false, true, true, false"
  })
  @DisplayName(
      "an attendant waits on the head once it arrives, and gives up if it cannot reach him")
  void stays(
      final boolean there, final boolean arrived, final boolean approaching, final boolean stays) {
    assertEquals(stays, Attendance.stays(there, arrived, approaching));
  }
}
