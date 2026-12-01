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
        Optional.empty());
  }

  static Stream<Arguments> turningBeats() {
    return Stream.of(
        Arguments.of(0, List.of(HEARTBEAT)),
        Arguments.of(20, List.of(HEARTBEAT)),
        Arguments.of(45, List.of(HEARTBEAT)),
        Arguments.of(46, List.of()),
        Arguments.of(75, List.of(BELL)),
        Arguments.of(100, List.of(BELL)));
  }

  @ParameterizedTest(name = "turning at tick {0} of 100 -> {1}")
  @MethodSource("turningBeats")
  @DisplayName("a turning's heart beats and stops before the bell, as it always has")
  void turningSounds(final int tick, final List<String> sounds) throws IOException {
    assertEquals(
        sounds, sounds(MomentSchedule.due(MomentAssets.script(Moment.TURNING).beats(), tick, 100)));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Moment.class)
  @DisplayName("no moment sounds a goat horn")
  void noGoatHorn(final Moment moment) throws IOException {
    assertFalse(
        sounds(MomentAssets.script(moment).beats()).stream()
            .anyMatch(sound -> sound.contains("goat_horn")));
  }

  @ParameterizedTest(name = "camera of {0} ticks")
  @CsvSource({"20", "100", "400"})
  @DisplayName("a turning's beats fall inside the camera, however long the server makes it")
  void turningFitsTheCamera(final int camera) throws IOException {
    for (final MomentBeat beat : MomentAssets.script(Moment.TURNING).beats()) {
      final int tick = beat.tick(camera);
      assertTrue(tick >= 0 && tick <= camera, beat + " at " + camera);
    }
  }

  @ParameterizedTest(name = "tick {0}: due {1}, before {2}")
  @CsvSource({"0, 1, 0", "5, 0, 1", "10, 2, 1", "11, 0, 3", "30, 1, 3", "31, 0, 4"})
  @DisplayName("beats are due on their own tick and behind once it has passed")
  void dueAndBefore(final int tick, final int due, final int before) {
    final List<MomentBeat> beats = List.of(at(0), at(10), at(10), at(30));
    assertEquals(due, MomentSchedule.due(beats, tick, 100).size());
    assertEquals(before, MomentSchedule.before(beats, tick, 100).size());
  }

  static Stream<Arguments> oathClips() {
    return Stream.of(
        Arguments.of(MomentBeat.Actor.SUBJECT, "player"),
        Arguments.of(MomentBeat.Actor.OFFICIANT, "hunter"));
  }

  @ParameterizedTest(name = "{0} plays clips from {1}")
  @MethodSource("oathClips")
  @DisplayName("each oath clip exists, and the next one starts before it runs out")
  void oathClipsChain(final MomentBeat.Actor actor, final String file) throws IOException {
    final MomentScript oath = MomentAssets.script(Moment.OATH);
    final int camera = oath.cameraTicks(0);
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

  @ParameterizedTest(name = "{0}")
  @CsvSource({"oath_rise"})
  @DisplayName("the player is on their feet exactly as the camera hands over to the card")
  void theRiseEndsOnTheCard(final String rise) throws IOException {
    final MomentScript oath = MomentAssets.script(Moment.OATH);
    final int camera = oath.cameraTicks(0);
    final MomentBeat beat =
        oath.beats().stream()
            .filter(
                candidate -> candidate.clip().filter(clip -> clip.name().equals(rise)).isPresent())
            .findFirst()
            .orElseThrow();
    assertEquals(camera, beat.tick(camera) + MomentAssets.clipTicks("player", rise));
    assertEquals(
        beat.tick(camera),
        oath.officiant().orElseThrow().resumeTick(),
        "a lost officiant skips to the rise");
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"nightborn:event.oath.choir", "nightborn:oath_spark"})
  @DisplayName("the choir and the first sparks land on the tick the player stands, not before")
  void theMomentLandsOnTheRise(final String effect) throws IOException {
    final MomentScript oath = MomentAssets.script(Moment.OATH);
    final int camera = oath.cameraTicks(0);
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

  @ParameterizedTest(name = "a card of {0} ticks")
  @CsvSource({"20", "60", "200"})
  @DisplayName("every oath beat plays even with the shortest card a server can set")
  void oathFitsTheShortestCard(final int card) throws IOException {
    final MomentScript oath = MomentAssets.script(Moment.OATH);
    final int camera = oath.cameraTicks(0);
    for (final MomentBeat beat : oath.beats()) {
      assertTrue(beat.tick(camera) < camera + card, beat + " is after the card");
    }
  }
}
