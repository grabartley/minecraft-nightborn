package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class StruggleLabelTest {

  static Stream<Arguments> labels() {
    return Stream.of(
        Arguments.of(Optional.of(true), Optional.empty(), Optional.of(StruggleLabel.PROMPT)),
        Arguments.of(Optional.of(false), Optional.empty(), Optional.of(StruggleLabel.HELD)),
        Arguments.of(Optional.of(true), Optional.of(true), Optional.of(StruggleLabel.PROMPT)),
        Arguments.of(
            Optional.empty(), Optional.of(true), Optional.of(StruggleLabel.VICTIM_STRUGGLES)),
        Arguments.of(Optional.empty(), Optional.of(false), Optional.empty()),
        Arguments.of(Optional.empty(), Optional.empty(), Optional.empty()));
  }

  @ParameterizedTest(name = "own grip {0}, my victim {1}: {2}")
  @MethodSource("labels")
  @DisplayName("a held player is told to struggle, and a vampire sees only a victim that can")
  void of(
      final Optional<Boolean> own,
      final Optional<Boolean> victim,
      final Optional<StruggleLabel> label) {
    assertEquals(label, StruggleLabel.of(own, victim));
  }

  @ParameterizedTest(name = "{0}: bar {1}")
  @MethodSource("bars")
  @DisplayName("only a struggle that can be won shows the bar")
  void bar(final StruggleLabel label, final boolean bar) {
    assertEquals(bar, label.bar());
  }

  static Stream<Arguments> bars() {
    return Stream.of(
        Arguments.of(StruggleLabel.PROMPT, true),
        Arguments.of(StruggleLabel.HELD, false),
        Arguments.of(StruggleLabel.VICTIM_STRUGGLES, true));
  }
}
