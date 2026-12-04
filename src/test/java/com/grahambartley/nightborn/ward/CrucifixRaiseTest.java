package com.grahambartley.nightborn.ward;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.config.NightbornConfig;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrucifixRaiseTest {

  private static final int RAISE = 80;
  private static final int REST = 80;
  private static final CrucifixRaise RAISED_AT_100 = new CrucifixRaise(180L, 260L, false, false);

  @ParameterizedTest(name = "tick {0}: raised {1}, resting {2}, ready {3}")
  @CsvSource({
    "100, true, false, false",
    "179, true, false, false",
    "180, false, true, false",
    "259, false, true, false",
    "260, false, false, true",
    "900, false, false, true"
  })
  @DisplayName("a raise lasts its time, then rests for its time, then is ready again")
  void phases(final long now, final boolean raised, final boolean resting, final boolean ready) {
    assertEquals(raised, RAISED_AT_100.raised(now));
    assertEquals(resting, RAISED_AT_100.resting(now));
    assertEquals(ready, RAISED_AT_100.ready(now));
  }

  @ParameterizedTest(name = "raise at {0}: allowed {1}")
  @CsvSource({"100, false", "150, false", "200, false", "259, false", "260, true"})
  @DisplayName("using it again while raised or resting does nothing")
  void raisesOnlyWhenReady(final long now, final boolean allowed) {
    assertEquals(allowed, RAISED_AT_100.raise(now, false, RAISE, REST).isPresent());
  }

  @ParameterizedTest(name = "off hand {0}")
  @CsvSource({"false", "true"})
  @DisplayName("a fresh raise holds for its time, rests after and remembers the hand")
  void freshRaise(final boolean offHand) {
    assertEquals(
        Optional.of(new CrucifixRaise(180L, 260L, offHand, false)),
        CrucifixRaise.NONE.raise(100L, offHand, RAISE, REST));
  }

  @ParameterizedTest(name = "raise {0} ticks, rest {1}: {2}")
  @CsvSource({"0, 80, false", "-1, 80, false", "1, 0, true"})
  @DisplayName("a raise needs time to hold, and a rest of nothing is allowed")
  void needsTime(final int raise, final int rest, final boolean allowed) {
    assertEquals(allowed, CrucifixRaise.NONE.raise(100L, false, raise, rest).isPresent());
  }

  @ParameterizedTest(name = "lowered at {0} -> rests until {1}")
  @CsvSource({"120, 200", "179, 259"})
  @DisplayName("swapping it out of the hand lowers it at once and starts the rest from then")
  void loweredEarly(final long now, final long restUntil) {
    final CrucifixRaise lowered = RAISED_AT_100.lowered(now, REST);
    assertEquals(new CrucifixRaise(now, restUntil, false, false), lowered);
    assertEquals(false, lowered.raised(now));
    assertEquals(true, lowered.lowering(now));
  }

  @ParameterizedTest(name = "lowering at {0} changes nothing")
  @CsvSource({"180", "220", "400"})
  @DisplayName("lowering one that is already down keeps its rest")
  void loweringWhenDownKeepsTheRest(final long now) {
    assertEquals(RAISED_AT_100, RAISED_AT_100.lowered(now, REST));
  }

  @ParameterizedTest(name = "tick {0}: lowering {1}, once settled {2}")
  @CsvSource({"179, false, false", "180, true, false", "400, true, false"})
  @DisplayName("it is seen lowering from the first tick it is down until that is settled, once")
  void lowersOnce(final long now, final boolean lowering, final boolean afterSettled) {
    assertEquals(lowering, RAISED_AT_100.lowering(now));
    assertEquals(afterSettled, RAISED_AT_100.settled().lowering(now));
  }

  @ParameterizedTest(name = "tick {0}: {1} rest ticks left")
  @CsvSource({"150, 0", "180, 80", "250, 10", "260, 0"})
  @DisplayName("rest left counts only the rest")
  void restLeft(final long now, final int left) {
    assertEquals(left, RAISED_AT_100.restTicksLeft(now));
  }

  @ParameterizedTest(name = "off hand {0}, left-handed {1}: {2}")
  @CsvSource({
    "false, false, crucifix_raise_right",
    "true, false, crucifix_raise_left",
    "false, true, crucifix_raise_left",
    "true, true, crucifix_raise_right"
  })
  @DisplayName("the arm that holds the crucifix is the arm that raises it")
  void clip(final boolean offHand, final boolean leftHanded, final String clip) {
    assertEquals(clip, CrucifixRaise.clip(offHand, leftHanded));
  }

  @ParameterizedTest(name = "{0}, {1}, off hand {2}, down {3}")
  @CsvSource({"0, 0, false, true", "180, 260, true, false", "5000000000, 5000000080, false, false"})
  @DisplayName("the state travels to every client intact")
  void packetRoundTrip(
      final long raisedUntil, final long restUntil, final boolean offHand, final boolean down) {
    final CrucifixRaise raise = new CrucifixRaise(raisedUntil, restUntil, offHand, down);
    final ByteBuf buf = Unpooled.buffer();
    CrucifixRaise.PACKET_CODEC.encode(buf, raise);
    assertEquals(raise, CrucifixRaise.PACKET_CODEC.decode(buf));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"crucifix_raise_right", "crucifix_raise_left"})
  @DisplayName("the player rig holds each raise for exactly the default raised time")
  void playerClipLastsTheRaise(final String clip) throws IOException {
    final JsonObject clips =
        JsonParser.parseString(
                Files.readString(
                    Path.of(
                        "src/client/resources/assets/nightborn/animations/entity/player.animation.json")))
            .getAsJsonObject()
            .getAsJsonObject("animations");
    assertEquals(
        NightbornConfig.DEFAULTS.wards().crucifixRaiseSeconds(),
        clips.getAsJsonObject(clip).get("animation_length").getAsDouble(),
        1.0E-9);
  }

  @ParameterizedTest(name = "tick {0}, holding {1}: lowered {2}, rest left {3}, cleared {4}")
  @CsvSource({
    "150, true, false, 0, false",
    "150, false, true, 80, false",
    "180, true, true, 80, false",
    "260, true, true, 0, true"
  })
  @DisplayName("each tick lowers it when its time ends or the hand lets go, once, then clears it")
  void step(
      final long now,
      final boolean holding,
      final boolean lowered,
      final int restLeft,
      final boolean cleared) {
    final CrucifixRaise.Step step = RAISED_AT_100.step(now, holding, REST);
    assertEquals(lowered, step.lowered());
    assertEquals(restLeft, step.restTicksLeft());
    assertEquals(cleared, step.cleared());
    assertFalse(step.next().lowering(now));
    assertFalse(step.next().step(now + 1, holding, REST).lowered());
  }
}
