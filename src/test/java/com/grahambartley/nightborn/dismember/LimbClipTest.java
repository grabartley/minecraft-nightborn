package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.mob.ShippedClips;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class LimbClipTest {

  private static final Path PLAYER_CLIPS =
      Path.of("src/client/resources/assets/nightborn/animations/entity/player.animation.json");
  private static final double TICKS_PER_SECOND = 20.0;

  @ParameterizedTest(name = "{0} {1}: {2}, timed as {3}")
  @CsvSource({
    "FIT, RIGHT_ARM, limb_fit_arm_right, limb_fit_arm",
    "FIT, LEFT_ARM, limb_fit_arm_left, limb_fit_arm",
    "FIT, RIGHT_LEG, limb_fit_leg_right, limb_fit_leg",
    "FIT, LEFT_LEG, limb_fit_leg_left, limb_fit_leg",
    "TAKE_OFF, RIGHT_ARM, limb_take_off_arm_right, limb_take_off_arm",
    "TAKE_OFF, LEFT_ARM, limb_take_off_arm_left, limb_take_off_arm",
    "TAKE_OFF, RIGHT_LEG, limb_take_off_leg_right, limb_take_off_leg",
    "TAKE_OFF, LEFT_LEG, limb_take_off_leg_left, limb_take_off_leg",
    "FITTED, RIGHT_ARM, limb_fitted, limb_fitted",
    "FITTED, LEFT_LEG, limb_fitted, limb_fitted",
    "FIT_OTHER, LEFT_ARM, limb_fit_other, limb_fit_other",
    "FIT_OTHER, RIGHT_LEG, limb_fit_other, limb_fit_other"
  })
  @DisplayName("a body working on itself plays a clip for that limb and side, another's does not")
  void clip(final LimbClip clip, final BodyPart part, final String name, final String timing) {
    assertEquals(name, clip.clip(part));
    assertEquals(timing, clip.timing(part));
  }

  @ParameterizedTest(name = "fitted by another {0}: {1}")
  @CsvSource({"false, FIT", "true, FITTED"})
  @DisplayName("a body fitted by another braces, and one fitting itself uses its own hand")
  void fitting(final boolean byAnother, final LimbClip clip) {
    assertEquals(clip, LimbClip.fitting(byAnother));
  }

  static Stream<Arguments> shipped() {
    return Stream.of(
            Arguments.of("player", LimbClip.FIT),
            Arguments.of("player", LimbClip.TAKE_OFF),
            Arguments.of("player", LimbClip.FITTED),
            Arguments.of("hunter", LimbClip.FIT),
            Arguments.of("hunter", LimbClip.FIT_OTHER))
        .flatMap(
            rig ->
                BodyPart.limbs().stream()
                    .map(part -> Arguments.of(rig.get()[0], rig.get()[1], part)));
  }

  @ParameterizedTest(name = "{0} rig: {1} {2}")
  @MethodSource("shipped")
  @DisplayName("every clip a rig is asked to play ships in that rig's animation file")
  void ships(final String rig, final LimbClip clip, final BodyPart part) {
    assertTrue(ShippedClips.of(rig).contains(clip.clip(part)), clip.clip(part));
  }

  static Stream<Arguments> landings() {
    return Stream.of(LimbClip.FIT, LimbClip.TAKE_OFF, LimbClip.FITTED)
        .flatMap(clip -> BodyPart.limbs().stream().map(part -> Arguments.of(clip, part)));
  }

  @ParameterizedTest(name = "{0} {1}")
  @MethodSource("landings")
  @DisplayName("each limb lands part way through its clip, never on the first frame or after it")
  void landsInsideTheClip(final LimbClip clip, final BodyPart part) throws IOException {
    final JsonObject clips =
        JsonParser.parseString(Files.readString(PLAYER_CLIPS))
            .getAsJsonObject()
            .getAsJsonObject("animations");
    final double seconds =
        clips.getAsJsonObject(clip.clip(part)).get("animation_length").getAsDouble();
    final int tick = SilverLimbTerms.DEFAULT.landTick(clip.timing(part));
    assertTrue(tick > 0, "lands after the first frame");
    assertTrue(tick < seconds * TICKS_PER_SECOND, "lands before the clip ends");
  }
}
