package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class MovedSettingsTest {

  static Stream<Arguments> duelMoves() {
    return Stream.of(
        Arguments.of(DuelSettings.ANSWER_NIGHTS, "answerNights"),
        Arguments.of(DuelSettings.REPEAT_NIGHTS, "repeatNights"),
        Arguments.of(DuelSettings.DUEL_REACH, "duelReach"),
        Arguments.of(DuelSettings.DUEL_RADIUS, "duelRadius"));
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("duelMoves")
  @DisplayName("each duel setting was once kept under households with the same key")
  void duelSettingsCameFromHouseholds(final Setting<?> setting, final String key) {
    assertEquals(
        List.of(new MovedSettings.Move("households", key, setting)),
        MovedSettings.formerPlaces(setting));
  }

  static Stream<Setting<?>> unmoved() {
    return Stream.of(
        HouseSettings.ADULT_MEMBERS, CoffinSettings.SLEEP_SHARE, DownedSettings.DOWNED_SECONDS);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("unmoved")
  @DisplayName("a setting that never moved has no former place")
  void unmovedHasNoFormerPlace(final Setting<?> setting) {
    assertEquals(List.of(), MovedSettings.formerPlaces(setting));
  }

  @ParameterizedTest(name = "{0}.{1}")
  @CsvSource({"households, answerNights", "old, a"})
  @DisplayName("a former place is named as its section and key")
  void namesTheFormerPlace(final String section, final String key) {
    assertEquals(
        section + "." + key, new MovedSettings.Move(section, key, DuelSettings.DUEL_REACH).id());
  }

  static Stream<Arguments> chains() {
    final MovedSettings.Move first = new MovedSettings.Move("old", "a", DuelSettings.DUEL_REACH);
    final MovedSettings.Move second = new MovedSettings.Move("older", "b", DuelSettings.DUEL_REACH);
    final MovedSettings.Move other = new MovedSettings.Move("old", "c", DuelSettings.DUEL_RADIUS);
    return Stream.of(
        Arguments.of(List.of(), List.of()),
        Arguments.of(List.of(other), List.of()),
        Arguments.of(List.of(first, other), List.of(first)),
        Arguments.of(List.of(first, other, second), List.of(first, second)));
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("chains")
  @DisplayName("every former place of a setting is found, in the order listed")
  void findsEveryFormerPlaceInOrder(
      final List<MovedSettings.Move> moves, final List<MovedSettings.Move> found) {
    assertEquals(found, MovedSettings.formerPlaces(moves, DuelSettings.DUEL_REACH));
  }
}
