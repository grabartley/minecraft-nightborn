package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;
import net.minecraft.util.Arm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SilverFitTest {

  static final long CUT_AT = 100L;
  static final int BLEED = 50;
  static final long HEALED = CUT_AT + BLEED;

  @ParameterizedTest(name = "lost {0}, {1}, {2}-handed, now {3}, vampire {4}: {5}")
  @CsvSource({
    "RIGHT_ARM, ARM, RIGHT, 150, false, RIGHT_ARM",
    "RIGHT_ARM, ARM, RIGHT, 120, false, ''",
    "RIGHT_ARM, ARM, RIGHT, 150, true, ''",
    "RIGHT_ARM, LEG, RIGHT, 150, false, ''",
    "RIGHT_ARM LEFT_ARM, ARM, RIGHT, 150, false, RIGHT_ARM",
    "RIGHT_ARM LEFT_ARM, ARM, LEFT, 150, false, LEFT_ARM",
    "LEFT_LEG, LEG, RIGHT, 150, false, LEFT_LEG",
    "RIGHT_ARM*, ARM, RIGHT, 150, false, ''",
    "RIGHT_ARM* LEFT_ARM, ARM, RIGHT, 150, false, LEFT_ARM",
    "HEAD, ARM, RIGHT, 150, false, ''",
    "'', LEG, RIGHT, 150, false, ''"
  })
  @DisplayName("silver fits a human's lost limb of its kind once the wound has closed")
  void fits(
      final String lost,
      final LimbKind kind,
      final Arm natural,
      final long now,
      final boolean vampire,
      final String expected) {
    assertEquals(part(expected), SilverFit.fits(body(lost), kind, natural, now, vampire));
  }

  @ParameterizedTest(name = "{0}, {1}-handed: {2}")
  @CsvSource({
    "RIGHT_ARM*, RIGHT, RIGHT_ARM",
    "RIGHT_LEG* LEFT_ARM*, RIGHT, LEFT_ARM",
    "RIGHT_ARM* LEFT_ARM*, LEFT, LEFT_ARM",
    "LEFT_LEG*, RIGHT, LEFT_LEG",
    "RIGHT_ARM, RIGHT, ''",
    "'', RIGHT, ''"
  })
  @DisplayName("taking off reaches for the arms first, sword arm first, then the legs")
  void takesOff(final String lost, final Arm natural, final String expected) {
    assertEquals(part(expected), SilverFit.takesOff(body(lost), natural));
  }

  @ParameterizedTest(name = "lost {0}, now {1}, vampire {2}: {3}")
  @CsvSource({
    "RIGHT_LEG, 150, false, RIGHT_LEG",
    "RIGHT_LEG, 120, false, ''",
    "RIGHT_LEG, 150, true, ''",
    "RIGHT_LEG LEFT_ARM, 150, false, LEFT_ARM",
    "RIGHT_ARM*, 150, false, ''",
    "RIGHT_ARM* LEFT_LEG, 150, false, LEFT_LEG",
    "HEAD, 150, false, ''"
  })
  @DisplayName("a cleric mends a human's closed limb wound, never silver and never a head")
  void mends(final String lost, final long now, final boolean vampire, final String expected) {
    assertEquals(part(expected), SilverFit.mends(body(lost), Arm.RIGHT, now, vampire));
  }

  @ParameterizedTest(name = "{0}, {1}-handed: silver strike {2}")
  @CsvSource({
    "RIGHT_ARM*, RIGHT, true",
    "LEFT_ARM*, RIGHT, false",
    "LEFT_ARM*, LEFT, true",
    "RIGHT_ARM LEFT_ARM*, RIGHT, true",
    "RIGHT_LEG*, RIGHT, false",
    "'', RIGHT, false"
  })
  @DisplayName("only a silver arm that is the fighting arm strikes as silver")
  void silverStrike(final String lost, final Arm natural, final boolean silver) {
    assertEquals(silver, SilverFit.silverStrike(body(lost), natural));
  }

  @ParameterizedTest(name = "chance {0}")
  @ValueSource(floats = {0.0F, 1.0F})
  @DisplayName("a camp fits every closed limb at full chance and none at zero")
  void campFittedAtTheEnds(final float chance) {
    final BodyState body = body("RIGHT_ARM LEFT_LEG");
    assertEquals(
        chance > 0.0F ? List.of(BodyPart.RIGHT_ARM, BodyPart.LEFT_LEG) : List.of(),
        SilverFit.campFitted(body, HEALED, chance, 7L));
    assertTrue(SilverFit.campFitted(body, CUT_AT + 1, 1.0F, 7L).isEmpty());
  }

  @ParameterizedTest(name = "seed {0}")
  @ValueSource(longs = {1L, 42L, -9L, 123456789L})
  @DisplayName("a camp rolls once per lost limb, so the same limb always gets the same answer")
  void campRollIsFixedPerLimb(final long seed) {
    final BodyState body = body("RIGHT_ARM");
    final List<BodyPart> first = SilverFit.campFitted(body, HEALED, 0.5F, seed);
    LongStream.range(0, 20)
        .forEach(
            later -> assertEquals(first, SilverFit.campFitted(body, HEALED + later, 0.5F, seed)));
  }

  @ParameterizedTest(name = "chance {0}, roll {1}, pick {2}: {3}")
  @CsvSource({
    "0.25, 0.1, 0.0, RIGHT_ARM",
    "0.25, 0.1, 0.3, LEFT_ARM",
    "0.25, 0.1, 0.6, RIGHT_LEG",
    "0.25, 0.1, 0.99, LEFT_LEG",
    "0.25, 0.25, 0.0, ''",
    "0.0, 0.0, 0.0, ''"
  })
  @DisplayName("an old soldier musters with one silver limb when the roll falls under the chance")
  void veteranLimb(
      final float chance, final double roll, final double pick, final String expected) {
    assertEquals(part(expected), SilverFit.veteranLimb(chance, roll, pick));
  }

  static BodyState body(final String lost) {
    BodyState body = BodyState.WHOLE;
    for (final String part : Arrays.stream(lost.split(" ")).filter(p -> !p.isEmpty()).toList()) {
      body =
          part.endsWith("*")
              ? body.fit(BodyPart.valueOf(part.substring(0, part.length() - 1)), CUT_AT)
              : body.cut(BodyPart.valueOf(part), CUT_AT, BLEED);
    }
    return body;
  }

  private static Optional<BodyPart> part(final String name) {
    return name.isEmpty() ? Optional.empty() : Optional.of(BodyPart.valueOf(name));
  }
}
