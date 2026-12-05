package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class HunterActionTest {

  private static final double TICKS_PER_SECOND = 20.0;

  private static JsonObject clips() throws IOException {
    return HunterRigClips.of("hunter");
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "-1, NONE",
    "0, NONE",
    "1, CROSSBOW_SHOT",
    "2, THROW_HOLY_WATER",
    "3, RAISE_CRUCIFIX",
    "4, LOWER_CRUCIFIX",
    "5, SHEATHE_WEAPON",
    "6, DRAW_WEAPON",
    "7, HAND_CROSSBOW_SHOT_LEFT",
    "8, HAND_CROSSBOW_SHOT_RIGHT",
    "9, HAND_CROSSBOW_RELOAD_LEFT",
    "10, HAND_CROSSBOW_RELOAD_RIGHT",
    "11, NONE"
  })
  void readsAnActionFromItsSyncedIndex(final int index, final HunterAction action) {
    assertEquals(action, HunterAction.byIndex(index));
  }

  static Stream<Arguments> rigActions() {
    return HunterRigClips.RIGS.stream()
        .flatMap(
            rig ->
                Arrays.stream(HunterAction.values())
                    .filter(action -> action != HunterAction.NONE)
                    .map(action -> Arguments.of(rig, action)));
  }

  @ParameterizedTest(name = "{0} has {1}")
  @MethodSource("rigActions")
  void everyHunterRigHoldsEveryAction(final String rig, final HunterAction action)
      throws IOException {
    assertTrue(HunterRigClips.of(rig).has(action.animation()));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(
      value = HunterAction.class,
      names = {"CROSSBOW_SHOT", "THROW_HOLY_WATER"})
  void aTimedActionLastsAsLongAsItsClipAndReleasesInsideIt(final HunterAction action)
      throws IOException {
    final double seconds =
        clips().getAsJsonObject(action.animation()).get("animation_length").getAsDouble();
    assertTrue(action.timed());
    assertEquals(seconds * TICKS_PER_SECOND, action.lengthTicks(), 0.001);
    assertTrue(action.releaseTick() > 0 && action.releaseTick() < action.lengthTicks());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(
      value = HunterAction.class,
      names = {"NONE", "RAISE_CRUCIFIX", "LOWER_CRUCIFIX"})
  void aHeldActionHasNoTimer(final HunterAction action) {
    assertEquals(false, action.timed());
  }

  @Test
  void theLoweringClipLastsAsLongAsTheHunterShowsIt() throws IOException {
    for (final String rig : HunterRigClips.RIGS) {
      assertEquals(
          HunterAction.LOWER_TICKS,
          HunterRigClips.of(rig)
                  .getAsJsonObject(HunterAction.LOWER_CRUCIFIX.animation())
                  .get("animation_length")
                  .getAsDouble()
              * TICKS_PER_SECOND,
          0.001,
          rig);
    }
  }
}
