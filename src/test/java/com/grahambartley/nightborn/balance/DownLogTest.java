package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DownLogTest {

  private static final UUID ONE = UUID.randomUUID();
  private static final UUID TWO = UUID.randomUUID();

  @ParameterizedTest(name = "steps {0}: downed {1}, staked {2}, rose {3}, seconds to stake {4}")
  @CsvSource({
    "'', 0, 0, 0, -1",
    "d1@20, 1, 0, 0, -1",
    "d1@20 u1@40, 1, 0, 1, -1",
    "d1@20 s@60 x1@60, 1, 1, 0, 2.0",
    "d1@20 u1@40 d1@50 s@90 x1@90, 2, 1, 1, 3.5",
    "d1@20 d2@30 u2@40, 2, 0, 1, -1",
    "s@10 x1@10, 0, 1, 0, -1",
    "d1@20 d1@21 d1@22, 1, 0, 0, -1"
  })
  void counts(
      final String steps,
      final int downed,
      final int staked,
      final int rose,
      final double secondsToStake) {
    final DownLog log = new DownLog();
    for (final String step : steps.isBlank() ? new String[0] : steps.split(" ")) {
      final String[] parts = step.split("@");
      final int tick = Integer.parseInt(parts[1]);
      final char kind = parts[0].charAt(0);
      final UUID who = parts[0].endsWith("2") ? TWO : ONE;
      switch (kind) {
        case 'd' -> log.sample(who, true, true, tick);
        case 'u' -> log.sample(who, false, true, tick);
        case 'x' -> log.sample(who, false, false, tick);
        default -> log.staked(tick);
      }
    }
    final DownLog.Summary summary = log.summary();
    assertEquals(downed, summary.downed());
    assertEquals(staked, summary.staked());
    assertEquals(rose, summary.rose());
    assertEquals(secondsToStake, summary.secondsToStake().orElse(-1.0), 1e-9);
  }
}
