package com.grahambartley.nightborn.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MomentScheduleTest {

  static final String HEARTBEAT = "minecraft:entity.warden.heartbeat";
  static final String BELL = "minecraft:block.bell.use";
  static final String ORGAN = "nightborn:event.turning.organ";

  private static List<String> sounds(final List<MomentBeat> beats) {
    return beats.stream()
        .flatMap(beat -> beat.sound().stream())
        .map(sound -> sound.sound().toString())
        .toList();
  }

  private static MomentBeat at(final int tick) {
    return new MomentBeat(
        Optional.of(tick),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        false);
  }

  static Stream<Arguments> turningBeats() {
    return Stream.of(
        Arguments.of(0, List.of(HEARTBEAT)),
        Arguments.of(18, List.of(HEARTBEAT)),
        Arguments.of(66, List.of(HEARTBEAT)),
        Arguments.of(96, List.of(HEARTBEAT)),
        Arguments.of(110, List.of()),
        Arguments.of(132, List.of(ORGAN)),
        Arguments.of(240, List.of(BELL)));
  }

  @ParameterizedTest(name = "turning at tick {0} -> {1}")
  @MethodSource("turningBeats")
  @DisplayName("a turning's heart slows and stops, the organ lifts them and a bell ends it")
  void turningSounds(final int tick, final List<String> sounds) throws IOException {
    final MomentScript turning = MomentAssets.script(Moment.TURNING);
    assertEquals(sounds, sounds(MomentSchedule.due(turning.beats(), tick, turning.cameraTicks())));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"TURNING"})
  @DisplayName("a turning's heartbeats come further apart each time")
  void theHeartSlows(final Moment moment) throws IOException {
    final MomentScript turning = MomentAssets.script(moment);
    final List<Integer> ticks =
        turning.beats().stream()
            .filter(
                beat ->
                    beat.sound()
                        .filter(sound -> sound.sound().toString().equals(HEARTBEAT))
                        .isPresent())
            .map(beat -> beat.tick(turning.cameraTicks()))
            .toList();
    assertTrue(ticks.size() >= 3);
    for (int i = 2; i < ticks.size(); i++) {
      assertTrue(ticks.get(i) - ticks.get(i - 1) > ticks.get(i - 1) - ticks.get(i - 2));
    }
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"TURNING"})
  @DisplayName("the eyes light once, while the camera is still on the player")
  void theEyesLightBeforeTheCard(final Moment moment) throws IOException {
    final MomentScript turning = MomentAssets.script(moment);
    final List<MomentBeat> lit = turning.beats().stream().filter(MomentBeat::eyes).toList();
    assertEquals(1, lit.size());
    assertTrue(lit.getFirst().tick(turning.cameraTicks()) < turning.cameraTicks());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Moment.class)
  @DisplayName("no moment sounds a goat horn")
  void noGoatHorn(final Moment moment) throws IOException {
    assertFalse(
        sounds(MomentAssets.script(moment).beats()).stream()
            .anyMatch(sound -> sound.contains("goat_horn")));
  }

  @ParameterizedTest(name = "tick {0}: due {1}, before {2}")
  @CsvSource({"0, 1, 0", "5, 0, 1", "10, 2, 1", "11, 0, 3", "30, 1, 3", "31, 0, 4"})
  @DisplayName("beats are due on their own tick and behind once it has passed")
  void dueAndBefore(final int tick, final int due, final int before) {
    final List<MomentBeat> beats = List.of(at(0), at(10), at(10), at(30));
    assertEquals(due, MomentSchedule.due(beats, tick, 100).size());
    assertEquals(before, MomentSchedule.before(beats, tick, 100).size());
  }

  static Stream<Arguments> clips() {
    return Stream.of(
        Arguments.of(Moment.OATH, MomentBeat.Actor.SUBJECT, "player"),
        Arguments.of(Moment.OATH, MomentBeat.Actor.OFFICIANT, "hunter"),
        Arguments.of(Moment.TURNING, MomentBeat.Actor.SUBJECT, "player"));
  }

  @ParameterizedTest(name = "{0}: {1} plays clips from {2}")
  @MethodSource("clips")
  @DisplayName("each clip exists, and the next one starts before it runs out")
  void clipsChain(final Moment moment, final MomentBeat.Actor actor, final String file)
      throws IOException {
    final MomentScript oath = MomentAssets.script(moment);
    final int camera = oath.cameraTicks();
    final List<MomentBeat> clips =
        oath.beats().stream()
            .filter(beat -> beat.clip().filter(clip -> clip.actor() == actor).isPresent())
            .toList();
    assertFalse(clips.isEmpty());
    for (int i = 0; i < clips.size(); i++) {
      final String name = clips.get(i).clip().orElseThrow().name();
      final int length = MomentAssets.clipTicks(file, name);
      assertTrue(length > 0, name + " is missing from " + file);
      final int ends = clips.get(i).tick(camera) + length;
      if (i + 1 < clips.size()) {
        assertTrue(ends >= clips.get(i + 1).tick(camera), name + " runs out before the next clip");
      }
    }
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"OATH, oath_rise", "TURNING, turning_land"})
  @DisplayName("the player is on their feet exactly as the camera hands over to the card")
  void theRiseEndsOnTheCard(final Moment moment, final String rise) throws IOException {
    final MomentScript oath = MomentAssets.script(moment);
    final int camera = oath.cameraTicks();
    final MomentBeat beat =
        oath.beats().stream()
            .filter(
                candidate -> candidate.clip().filter(clip -> clip.name().equals(rise)).isPresent())
            .findFirst()
            .orElseThrow();
    assertEquals(camera, beat.tick(camera) + MomentAssets.clipTicks("player", rise));
    oath.officiant()
        .ifPresent(
            officiant ->
                assertEquals(
                    beat.tick(camera),
                    officiant.resumeTick(),
                    "a lost officiant skips to the rise"));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"nightborn:event.oath.choir", "nightborn:oath_spark"})
  @DisplayName("the choir and the first sparks land on the tick the player stands, not before")
  void theMomentLandsOnTheRise(final String effect) throws IOException {
    final MomentScript oath = MomentAssets.script(Moment.OATH);
    final int camera = oath.cameraTicks();
    final int first =
        oath.beats().stream()
            .filter(
                beat ->
                    beat.sound()
                            .filter(sound -> sound.sound().toString().equals(effect))
                            .isPresent()
                        || beat.burst()
                            .filter(burst -> burst.particle().toString().equals(effect))
                            .isPresent())
            .mapToInt(beat -> beat.tick(camera))
            .min()
            .orElseThrow();
    assertEquals(camera, first);
  }

  @ParameterizedTest(name = "{0} with a card of {1} ticks")
  @CsvSource({"OATH, 20", "OATH, 200", "TURNING, 20", "TURNING, 200"})
  @DisplayName("every beat plays even with the shortest card a server can set")
  void fitsTheShortestCard(final Moment moment, final int card) throws IOException {
    final MomentScript oath = MomentAssets.script(moment);
    final int camera = oath.cameraTicks();
    for (final MomentBeat beat : oath.beats()) {
      assertTrue(beat.tick(camera) < camera + card, beat + " is after the card");
    }
  }
}
