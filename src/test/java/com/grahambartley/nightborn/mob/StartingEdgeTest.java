package com.grahambartley.nightborn.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StartingEdgeTest {

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({"ffff, ----", "tttt, ----", "fftt, --S-", "ftft, -S-S", "tfft, ---S", "tftf, --S-"})
  @DisplayName(
      "the edge fires once, on the tick the state starts, and never for a state already on when"
          + " first seen")
  void fires(final String active, final String expected) {
    final StartingEdge edge = new StartingEdge();
    final List<String> seen = new ArrayList<>();
    for (final char tick : active.toCharArray()) {
      seen.add(edge.started(tick == 't') ? "S" : "-");
    }
    assertEquals(expected, String.join("", seen));
  }

  @ParameterizedTest(name = "starting pose {0}, finished {1}: still starting {2}")
  @CsvSource({
    "true, false, true",
    "true, true, false",
    "false, false, false",
    "false, true, false"
  })
  @DisplayName("the start holds while its clip plays and clears once it ends or another pose wins")
  void latch(final boolean startingPose, final boolean finished, final boolean stillStarting) {
    final StartingEdge edge = new StartingEdge();
    edge.started(false);
    edge.started(true);
    assertEquals(true, edge.starting());
    edge.shown(startingPose, finished);
    assertEquals(stillStarting, edge.starting());
  }
}
