package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RegrowRulesTest {

  private static final int FULL = 24_000;
  private static final long CUT_AT = 100L;
  private static final int BLEED = 400;

  private static BodyState body(final BodyPart part, final LostPart lost) {
    return new BodyState(Map.of(part, lost), CUT_AT);
  }

  private static LostPart cut() {
    return LostPart.missing(CUT_AT, BLEED);
  }

  private static LostPart growing(final int left) {
    return cut().regrowing(new Regrow(left, FULL));
  }

  @ParameterizedTest(name = "age {0}: pulses {1}")
  @CsvSource({"0, true", "20, true", "400, true", "1, false", "19, false", "21, false"})
  @DisplayName("regrowth is counted once a second")
  void pulses(final int age, final boolean pulses) {
    assertEquals(pulses, RegrowRules.pulses(age));
  }

  @ParameterizedTest(name = "{0} minutes: {1} ticks")
  @CsvSource({"20, 24000", "1, 1200", "0, 1", "240, 288000"})
  @DisplayName("the regrow time is set in minutes and is never zero")
  void fullTicks(final int minutes, final int ticks) {
    assertEquals(ticks, RegrowRules.fullTicks(minutes));
  }

  @ParameterizedTest(name = "mends {0}, healing speed {1}: {2}")
  @CsvSource({
    "true, 0.0, 20",
    "true, 1.0, 40",
    "true, 0.5, 30",
    "true, 4.0, 100",
    "true, -1.0, 20",
    "false, 0.0, 0",
    "false, 4.0, 0"
  })
  @DisplayName(
      "a body that mends counts a second each second, healing speed shortens it as it"
          + " shortens healing, and a body that cannot heal does not regrow")
  void advance(final boolean mends, final double healingSpeed, final int ticks) {
    assertEquals(ticks, RegrowRules.advance(mends, healingSpeed));
  }

  @ParameterizedTest(name = "left {0}, healing speed {1}: {2} s")
  @CsvSource({
    "24000, 0.0, 1200",
    "24000, 1.0, 600",
    "21, 0.0, 2",
    "20, 0.0, 1",
    "0, 0.0, 0",
    "24000, 0.5, 800",
    "100, 0.33, 4"
  })
  @DisplayName("the seconds left round up so a sign never shows done before the part is back")
  void secondsLeft(final int left, final double healingSpeed, final int seconds) {
    assertEquals(seconds, RegrowRules.secondsLeft(new Regrow(left, FULL), healingSpeed));
  }

  @ParameterizedTest(name = "now {0}")
  @ValueSource(longs = {CUT_AT, CUT_AT + BLEED - 1})
  @DisplayName("a part still bleeding has no regrow timer yet")
  void bleedingWaits(final long now) {
    final BodyState before = body(BodyPart.LEFT_ARM, cut());
    final RegrowRules.Outcome outcome = RegrowRules.tick(before, now, FULL, 20);
    assertSame(before, outcome.body());
    assertEquals(Set.of(), outcome.regrown());
  }

  @ParameterizedTest(name = "advance {0}")
  @ValueSource(ints = {0, 20, 100})
  @DisplayName("once the wound closes the timer starts full, and only counts from the next pulse")
  void closedStarts(final int advance) {
    final RegrowRules.Outcome outcome =
        RegrowRules.tick(body(BodyPart.LEFT_ARM, cut()), CUT_AT + BLEED, FULL, advance);
    assertEquals(body(BodyPart.LEFT_ARM, growing(FULL)), outcome.body());
    assertEquals(Set.of(), outcome.regrown());
  }

  @ParameterizedTest(name = "left {0} advanced {1}: left {2}")
  @CsvSource({"24000, 20, 23980", "500, 40, 460", "500, 0, 500"})
  @DisplayName("a running timer counts down by the advance")
  void counts(final int left, final int advance, final int after) {
    final RegrowRules.Outcome outcome =
        RegrowRules.tick(body(BodyPart.RIGHT_LEG, growing(left)), 9_000L, FULL, advance);
    assertEquals(body(BodyPart.RIGHT_LEG, growing(after)), outcome.body());
    assertEquals(Set.of(), outcome.regrown());
  }

  @ParameterizedTest(name = "left {0} advanced {1}")
  @CsvSource({"20, 20", "5, 20", "1, 100"})
  @DisplayName("a timer that runs out gives the part back whole")
  void regrows(final int left, final int advance) {
    final RegrowRules.Outcome outcome =
        RegrowRules.tick(body(BodyPart.HEAD, growing(left)), 9_000L, FULL, advance);
    assertEquals(BodyState.WHOLE.parts(), outcome.body().parts());
    assertEquals(Set.of(BodyPart.HEAD), outcome.regrown());
  }

  @ParameterizedTest(name = "advance {0}")
  @ValueSource(ints = {0, 20, 24_000})
  @DisplayName("a replaced limb never regrows and is kept as it is")
  void replacedKept(final int advance) {
    final LostPart silver = new LostPart(LimbCondition.REPLACED, CUT_AT, 0, Optional.empty());
    final BodyState before = body(BodyPart.RIGHT_ARM, silver);
    final RegrowRules.Outcome outcome = RegrowRules.tick(before, 9_000L, FULL, advance);
    assertSame(before, outcome.body());
    assertEquals(Set.of(), outcome.regrown());
  }

  @ParameterizedTest(name = "advance {0}")
  @ValueSource(ints = {20, 40})
  @DisplayName("each part keeps its own timer, so the older cut comes back first")
  void ownTimers(final int advance) {
    final BodyState before =
        new BodyState(
            Map.of(BodyPart.LEFT_ARM, growing(advance), BodyPart.LEFT_LEG, growing(FULL)), CUT_AT);
    final RegrowRules.Outcome outcome = RegrowRules.tick(before, 9_000L, FULL, advance);
    assertEquals(
        new BodyState(Map.of(BodyPart.LEFT_LEG, growing(FULL - advance)), CUT_AT), outcome.body());
    assertEquals(Set.of(BodyPart.LEFT_ARM), outcome.regrown());
  }

  @ParameterizedTest(name = "left {0}, share {1}: left {2}")
  @CsvSource({"24000, 0.1, 21600", "1000, 0.0, 1000", "24000, 0.5, 12000"})
  @DisplayName("draining a victim dry takes a share of the whole time off every running timer")
  void shorten(final int left, final double share, final int after) {
    final RegrowRules.Outcome outcome =
        RegrowRules.shorten(body(BodyPart.LEFT_ARM, growing(left)), share);
    assertEquals(body(BodyPart.LEFT_ARM, growing(after)), outcome.body());
    assertEquals(Set.of(), outcome.regrown());
  }

  @ParameterizedTest(name = "left {0}, share {1}")
  @CsvSource({"2000, 0.1", "2400, 0.1", "1, 0.01"})
  @DisplayName("draining can finish a timer that was nearly done")
  void shortenFinishes(final int left, final double share) {
    final RegrowRules.Outcome outcome =
        RegrowRules.shorten(body(BodyPart.RIGHT_ARM, growing(left)), share);
    assertEquals(Map.of(), outcome.body().parts());
    assertEquals(Set.of(BodyPart.RIGHT_ARM), outcome.regrown());
  }

  @ParameterizedTest(name = "share {0}")
  @ValueSource(doubles = {0.1, 1.0})
  @DisplayName("draining leaves a wound that is still bleeding alone")
  void shortenSkipsBleeding(final double share) {
    final BodyState before = body(BodyPart.LEFT_LEG, cut());
    assertSame(before, RegrowRules.shorten(before, share).body());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"LEFT_ARM", "HEAD"})
  @DisplayName("a day's rest in a coffin brings every lost part back at once, bleeding or not")
  void regrowAll(final BodyPart part) {
    final LostPart silver = new LostPart(LimbCondition.REPLACED, CUT_AT, 0, Optional.empty());
    final BodyState before =
        new BodyState(
            Map.of(part, cut(), BodyPart.RIGHT_LEG, growing(9_000), BodyPart.RIGHT_ARM, silver),
            CUT_AT);
    final RegrowRules.Outcome outcome = RegrowRules.regrowAll(before);
    assertEquals(Map.of(BodyPart.RIGHT_ARM, silver), outcome.body().parts());
    assertEquals(Set.of(part, BodyPart.RIGHT_LEG), outcome.regrown());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(ints = {0, 20})
  @DisplayName("a whole body has nothing to regrow")
  void whole(final int advance) {
    assertSame(BodyState.WHOLE, RegrowRules.tick(BodyState.WHOLE, 0L, FULL, advance).body());
    assertSame(BodyState.WHOLE, RegrowRules.regrowAll(BodyState.WHOLE).body());
  }

  @ParameterizedTest(name = "left {0}")
  @ValueSource(ints = {500, 20})
  @DisplayName("an outcome knows whether it changed the body")
  void changed(final int left) {
    final BodyState before = body(BodyPart.LEFT_ARM, growing(left));
    assertEquals(true, RegrowRules.tick(before, 9_000L, FULL, 20).changed(before));
    assertEquals(false, RegrowRules.tick(before, 9_000L, FULL, 0).changed(before));
  }
}
