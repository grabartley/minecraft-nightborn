package com.grahambartley.nightborn.mind;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CommandRulesTest {

  @ParameterizedTest(name = "player {0}, mesmerised by caster {1}, boss {2}: commandable {3}")
  @CsvSource({
    "false, true, false, true",
    "true, true, false, false",
    "false, false, false, false",
    "false, true, true, false"
  })
  @DisplayName(
      "only a creature the caster holds mesmerised can be commanded, never a player or boss")
  void commandable(
      final boolean player, final boolean held, final boolean boss, final boolean commandable) {
    assertEquals(commandable, CommandRules.commandable(player, held, boss));
  }

  @ParameterizedTest(name = "distance {0}, now {1}, last {2}: strikes {3}")
  @CsvSource({"1.5, 100, 70, true", "1.5, 100, 90, false", "3.0, 100, 0, false"})
  @DisplayName("a commanded creature strikes when close, once a second")
  void strikes(final double distance, final long now, final long last, final boolean strikes) {
    assertEquals(strikes, CommandRules.strikes(distance, now, last));
  }

  @ParameterizedTest(name = "distance {0}, gap {1}: closes in {2}")
  @CsvSource({"5.0, 3.0, true", "2.0, 3.0, false"})
  @DisplayName("a commanded creature walks only while too far away")
  void closes(final double distance, final double gap, final boolean closes) {
    assertEquals(closes, CommandRules.closesIn(distance, gap));
  }

  @ParameterizedTest(name = "subject hunter, target {0}: foe {1}")
  @CsvSource({"hunter,", "villager, villager", "golem, golem", ","})
  @DisplayName("a commanded creature is never sent against itself, and no target means no foe")
  void foe(final String target, final String foe) {
    assertEquals(Optional.ofNullable(foe), CommandRules.foe("hunter", target));
  }

  @ParameterizedTest(name = "subject hunter, foes {0}: sent against {1}")
  @CsvSource({
    "'',",
    "hunter:3,",
    "hunter:3;knight:6, knight",
    "hunter:2;knight:9;squire:4;page:7, squire",
    "hunter:1;knight:10, knight",
    "hunter:2;knight:13,",
    "hunter:2;knight:12, knight"
  })
  @DisplayName(
      "a mob sends the creature at its nearest other foe in range, never at the creature itself")
  void nearestFoe(final String foes, final String sent) {
    final Map<String, Double> distances =
        Arrays.stream(foes.split(";"))
            .filter(entry -> !entry.isEmpty())
            .map(entry -> entry.split(":"))
            .collect(
                Collectors.toMap(
                    entry -> entry[0],
                    entry -> Double.parseDouble(entry[1]),
                    (first, second) -> first,
                    LinkedHashMap::new));
    assertEquals(
        Optional.ofNullable(sent),
        CommandRules.nearestFoe("hunter", distances.keySet(), distances::get, 12.0));
  }

  @ParameterizedTest(name = "foe {0}: order {1}")
  @CsvSource({"knight, ATTACK", "squire, ATTACK", ","})
  @DisplayName("a mob only ever orders a creature to fight, and gives no order with no foe")
  void mobOrder(final String foe, final CommandOrder order) {
    assertEquals(Optional.ofNullable(order), CommandRules.mobOrder(Optional.ofNullable(foe)));
  }
}
