package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import software.bernie.geckolib.animation.RawAnimation;

class TrickHingeTest {

  static Stream<Arguments> cases() {
    return Stream.of(
        Arguments.of(null, TrickForm.SHORT, Optional.empty(), TrickHinge.SHORT),
        Arguments.of(null, TrickForm.LONG, Optional.empty(), TrickHinge.LONG),
        Arguments.of(
            TrickHinge.SHORT, TrickForm.SHORT, Optional.of(TrickForm.LONG), TrickHinge.OPENING),
        Arguments.of(
            TrickHinge.LONG, TrickForm.LONG, Optional.of(TrickForm.SHORT), TrickHinge.CLOSING),
        Arguments.of(TrickHinge.OPENING, TrickForm.LONG, Optional.empty(), TrickHinge.OPENING),
        Arguments.of(TrickHinge.CLOSING, TrickForm.SHORT, Optional.empty(), TrickHinge.CLOSING),
        Arguments.of(TrickHinge.OPENING, TrickForm.SHORT, Optional.empty(), TrickHinge.SHORT));
  }

  @ParameterizedTest(name = "{1}, changing {2}")
  @MethodSource("cases")
  @DisplayName("the hinge swings while a change runs and rests in the form after it")
  void next(
      final RawAnimation current,
      final TrickForm form,
      final Optional<TrickForm> changing,
      final RawAnimation expected) {
    assertSame(expected, TrickHinge.next(current, form, changing));
  }
}
