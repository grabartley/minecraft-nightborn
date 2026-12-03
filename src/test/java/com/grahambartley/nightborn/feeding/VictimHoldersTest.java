package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class VictimHoldersTest {

  static final UUID FIRST = new UUID(0L, 1L);
  static final UUID SECOND = new UUID(0L, 2L);

  private static VictimHolders.Holder holder(
      final UUID vampire, final long started, final float grip, final double struggle) {
    return new VictimHolders.Holder(vampire, started, grip, struggle, false);
  }

  static Stream<Arguments> leads() {
    return Stream.of(
        Arguments.of(List.of(holder(FIRST, 10, 0.02F, 1.0)), FIRST),
        Arguments.of(List.of(holder(SECOND, 5, 0.02F, 1.0), holder(FIRST, 10, 0.02F, 1.0)), SECOND),
        Arguments.of(List.of(holder(SECOND, 10, 0.02F, 1.0), holder(FIRST, 10, 0.02F, 1.0)), FIRST),
        Arguments.of(
            List.of(holder(FIRST, 10, 0.02F, 1.0), holder(SECOND, 20, 0.02F, 1.0)), FIRST));
  }

  @ParameterizedTest(name = "{0}: lead {1}")
  @MethodSource("leads")
  @DisplayName("the vampire that took hold first leads, and a tie goes the same way every time")
  void lead(final List<VictimHolders.Holder> holders, final UUID lead) {
    assertEquals(lead, VictimHolders.lead(holders).orElseThrow().vampire());
  }

  @ParameterizedTest(name = "grips {0}: {1} a tick")
  @CsvSource({"0.02, 0.02", "0.02;0.024, 0.044", "0.6;0.7, 1.0", "'', 0.0"})
  @DisplayName("every holder's grip pulls the one bar back, never past all of it")
  void gripPerTick(final String grips, final float expected) {
    final List<VictimHolders.Holder> holders =
        grips.isEmpty()
            ? List.of()
            : Arrays.stream(grips.split(";"))
                .map(grip -> holder(UUID.randomUUID(), 0, Float.parseFloat(grip), 1.0))
                .toList();
    assertEquals(expected, VictimHolders.gripPerTick(holders), 1.0E-6F);
  }

  @ParameterizedTest(name = "struggles {0}: {1}")
  @CsvSource({"1.0, 1.0", "1.0;0.7, 0.7", "0.9;0.8;1.0, 0.8", "'', 1.0"})
  @DisplayName(
      "the strongest Iron Grip among the holders weakens the victim, whoever was found first")
  void victimStruggle(final String struggles, final double expected) {
    final List<VictimHolders.Holder> holders =
        struggles.isEmpty()
            ? List.of()
            : Arrays.stream(struggles.split(";"))
                .map(struggle -> holder(UUID.randomUUID(), 0, 0.02F, Double.parseDouble(struggle)))
                .toList();
    assertEquals(expected, VictimHolders.victimStruggle(holders), 1.0E-9);
  }

  @ParameterizedTest(name = "finishers {0}: {1}")
  @CsvSource({"false, false", "true, true", "false;true, true", "false;false, false"})
  @DisplayName("a victim held in any finisher cannot struggle")
  void finisher(final String finishers, final boolean expected) {
    final List<VictimHolders.Holder> holders =
        Arrays.stream(finishers.split(";"))
            .map(
                finisher ->
                    new VictimHolders.Holder(
                        UUID.randomUUID(), 0, 0.02F, 1.0, Boolean.parseBoolean(finisher)))
            .toList();
    assertEquals(expected, VictimHolders.finisher(holders));
  }
}
