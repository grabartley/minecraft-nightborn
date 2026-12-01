package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.client.state.GoreLevel;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WoundLooksTest {

  static final BodyState OLD_AND_NEW =
      BodyState.WHOLE.cut(BodyPart.LEFT_ARM, 0L, 100).cut(BodyPart.HEAD, 1000L, 100);

  @ParameterizedTest(name = "at {0}, vampire {1}, gore {2}")
  @CsvSource({"1050, false, FULL", "1050, true, FULL", "1050, false, REDUCED", "1050, false, OFF"})
  @DisplayName("each lost part is grouped under its own look, so an old and a new cut differ")
  void groups(final long now, final boolean vampire, final GoreLevel gore) {
    final Map<WoundLook, Set<BodyPart>> looks = WoundLooks.byLook(OLD_AND_NEW, now, vampire, gore);
    final WoundLook fresh =
        gore == GoreLevel.OFF
            ? WoundLook.WRAPPED
            : gore == GoreLevel.REDUCED ? WoundLook.DRIED : WoundLook.FRESH;
    final WoundLook old =
        gore == GoreLevel.OFF ? WoundLook.WRAPPED : vampire ? fresh : WoundLook.CLOSED;
    final Map<WoundLook, Set<BodyPart>> expected =
        fresh == old
            ? Map.of(fresh, Set.of(BodyPart.LEFT_ARM, BodyPart.HEAD))
            : Map.of(fresh, Set.of(BodyPart.HEAD), old, Set.of(BodyPart.LEFT_ARM));
    assertEquals(expected, looks);
  }

  @ParameterizedTest(name = "gore {0}")
  @CsvSource({"FULL", "OFF"})
  @DisplayName("a whole body has no wounds to draw")
  void whole(final GoreLevel gore) {
    assertEquals(Map.of(), WoundLooks.byLook(BodyState.WHOLE, 0L, false, gore));
  }
}
