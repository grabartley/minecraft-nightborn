package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.bernie.geckolib.animation.RawAnimation;

class PistolClipsTest {

  private static final Map<String, RawAnimation> CLIPS =
      Map.of(
          "none", RawAnimation.begin(),
          "spanned", PistolClips.SPANNED,
          "rest", PistolClips.REST,
          "fire_rest", PistolClips.FIRE_TO_REST,
          "fire_spanned", PistolClips.FIRE_TO_SPANNED);

  @ParameterizedTest(name = "{0}, loaded {1}, sparked {2}: {3}")
  @CsvSource({
    "none, false, false, rest",
    "none, true, false, spanned",
    "spanned, false, true, fire_rest",
    "spanned, true, true, fire_spanned",
    "fire_rest, false, true, fire_rest",
    "fire_rest, false, false, fire_rest",
    "fire_rest, true, false, spanned",
    "fire_spanned, true, false, fire_spanned",
    "fire_spanned, false, false, rest",
    "rest, true, false, spanned"
  })
  @DisplayName("the wheel spins once on each spark and the cock shows whether the gun is loaded")
  void next(
      final String current, final boolean loaded, final boolean sparked, final String expected) {
    assertSame(CLIPS.get(expected), PistolClips.next(CLIPS.get(current), loaded, sparked));
  }

  @ParameterizedTest(name = "seen {0}, now {1}: {2}")
  @CsvSource({"-1, 4, false", "4, 4, false", "4, 5, true", "255, 0, true"})
  @DisplayName("a spark is seen only once the gun has been watched")
  void sparked(final int seen, final int sparks, final boolean sparked) {
    assertEquals(sparked, PistolClips.sparked(seen, sparks));
  }
}
