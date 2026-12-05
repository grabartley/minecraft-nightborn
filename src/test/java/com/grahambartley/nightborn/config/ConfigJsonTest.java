package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigJsonTest {

  @Test
  @DisplayName("an empty object reads as defaults with no problems")
  void emptyIsDefaults() {
    final ConfigFormat.Read<NightbornConfig> read = ConfigJson.read(new JsonObject());
    assertEquals(NightbornConfig.DEFAULTS, read.value());
    assertTrue(read.problems().isEmpty());
  }

  @Test
  @DisplayName("written settings read back unchanged")
  void roundTrips() {
    final NightbornConfig config =
        NightbornConfig.DEFAULTS
            .with(FeedingSettings.BOTTLE_SIZE, 9)
            .with(TurningSettings.PLAYERS_CAN_TURN_PLAYERS, false)
            .with(BloodSettings.PLAYER_BLOOD, 400);
    assertEquals(config, ConfigJson.read(ConfigJson.write(config)).value());
  }

  @Test
  @DisplayName("settings are written grouped by section")
  void groupsBySection() {
    final JsonObject json = ConfigJson.write(NightbornConfig.DEFAULTS);
    assertEquals(30, json.getAsJsonObject("downed").get("downedSeconds").getAsInt());
    assertEquals(false, json.getAsJsonObject("factions").get("showInPlayerList").getAsBoolean());
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({"999, 600", "-3, 5", "2, 5", "600, 600"})
  @DisplayName("out of range numbers are clamped and reported")
  void clampsOutOfRange(final long written, final int loaded) {
    final ConfigFormat.Read<NightbornConfig> read =
        read("{\"downed\":{\"escapeSeconds\":" + written + "}}");
    assertEquals(loaded, read.value().downed().escapeSeconds());
    assertEquals(written >= 5 && written <= 600, read.problems().isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {"\"thirty\"", "true", "1.5", "{}", "[1]"})
  @DisplayName("a wrong type for a number falls back to its default and is reported")
  void wrongNumberType(final String value) {
    final ConfigFormat.Read<NightbornConfig> read =
        read("{\"downed\":{\"downedSeconds\":" + value + "}}");
    assertEquals(30, read.value().downed().downedSeconds());
    assertEquals(1, read.problems().size());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {"\"yes\"", "1", "null"})
  @DisplayName("a wrong type for a toggle falls back to its default and is reported")
  void wrongToggleType(final String value) {
    final ConfigFormat.Read<NightbornConfig> read =
        read("{\"downed\":{\"hardcoreVampireDeath\":" + value + "}}");
    assertEquals(false, read.value().downed().hardcoreVampireDeath());
    assertEquals(1, read.problems().size());
  }

  @Test
  @DisplayName("a section that is not an object is ignored")
  void badSectionIgnored() {
    assertEquals(NightbornConfig.DEFAULTS, read("{\"sun\":5}").value());
  }

  static Stream<Arguments> movedDuelSettings() {
    return Stream.of(
        Arguments.of(named(DuelSettings.ANSWER_NIGHTS), 5, null, 5),
        Arguments.of(named(DuelSettings.ANSWER_NIGHTS), null, 9, 9),
        Arguments.of(named(DuelSettings.ANSWER_NIGHTS), 5, 9, 9),
        Arguments.of(named(DuelSettings.REPEAT_NIGHTS), 12, null, 12),
        Arguments.of(named(DuelSettings.REPEAT_NIGHTS), null, 20, 20),
        Arguments.of(named(DuelSettings.REPEAT_NIGHTS), 12, 20, 20),
        Arguments.of(named(DuelSettings.DUEL_REACH), 10, null, 10),
        Arguments.of(named(DuelSettings.DUEL_REACH), null, 4, 4),
        Arguments.of(named(DuelSettings.DUEL_REACH), 10, 4, 4),
        Arguments.of(named(DuelSettings.DUEL_RADIUS), 16, null, 16),
        Arguments.of(named(DuelSettings.DUEL_RADIUS), null, 12, 12),
        Arguments.of(named(DuelSettings.DUEL_RADIUS), 16, 12, 12));
  }

  @ParameterizedTest(name = "{0}: households {1}, duels {2} -> {3}")
  @MethodSource("movedDuelSettings")
  @DisplayName("a duel setting left under households is kept until duels has its own value")
  void readsMovedDuelSettings(
      final IntSetting setting, final Integer old, final Integer current, final int loaded) {
    final JsonObject root = new JsonObject();
    if (old != null) {
      root.add("households", single(setting.key(), old));
    }
    if (current != null) {
      root.add("duels", single(setting.key(), current));
    }
    final ConfigFormat.Read<NightbornConfig> read = ConfigJson.read(root);
    assertEquals(loaded, setting.get(read.value()));
    assertTrue(read.problems().isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"households\":{\"answerNights\":\"x\"}}|households.answerNights is not a whole number, using 3",
        "{\"households\":{\"duelRadius\":99}}|households.duelRadius=99 is outside 4..32, clamped to 32",
        "{\"duels\":{\"duelRadius\":99}}|duels.duelRadius=99 is outside 4..32, clamped to 32"
      })
  @DisplayName("a problem names the place in the file where the bad value was found")
  void problemNamesWhereTheValueWas(final String json, final String problem) {
    assertEquals(List.of(problem), read(json).problems());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"answerNights, 5", "repeatNights, 12", "duelReach, 10", "duelRadius, 16"})
  @DisplayName("a config written after reading an old file keeps a duel setting under duels only")
  void rewritesMovedDuelSettings(final String key, final int value) {
    final JsonObject root = new JsonObject();
    root.add("households", single(key, value));
    final JsonObject written = ConfigJson.write(ConfigJson.read(root).value());
    assertEquals(value, written.getAsJsonObject("duels").get(key).getAsInt());
    assertFalse(written.getAsJsonObject("households").has(key));
  }

  private static JsonObject single(final String key, final int value) {
    final JsonObject section = new JsonObject();
    section.addProperty(key, value);
    return section;
  }

  private static ConfigFormat.Read<NightbornConfig> read(final String json) {
    return ConfigJson.read(JsonParser.parseString(json).getAsJsonObject());
  }

  private static Named<IntSetting> named(final IntSetting setting) {
    return Named.of(setting.id(), setting);
  }
}
