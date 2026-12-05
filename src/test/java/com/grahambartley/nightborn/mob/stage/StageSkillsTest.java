package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.mob.brain.ChoiceFixtures;
import com.grahambartley.nightborn.skill.Skill;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class StageSkillsTest {

  private static StageSkills parse(final String json) {
    return StageSkills.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"nightborn:core/blood_rush, 6", "nightborn:core/thick_blood, 2", "x:y, 2"})
  @DisplayName("a skill named in the weights uses its own weight, others the other weight")
  void weight(final String skill, final int weight) {
    final StageSkills skills =
        parse(
            "{\"count\": 2, \"weights\": {\"nightborn:core/blood_rush\": 6}, \"other_weight\": 2}");
    assertEquals(weight, skills.weight(Identifier.of(skill)));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"count\": 0} | true",
        "{\"count\": 64} | true",
        "{\"count\": 65} | false",
        "{\"count\": -1} | false",
        "{\"count\": 2, \"weights\": {\"a:b\": 1001}} | false",
        "{\"weights\": {}} | true",
        "{\"points\": 48} | true",
        "{\"points\": 1000} | true",
        "{\"points\": 1001} | false",
        "{\"points\": -1} | false",
        "{\"points\": 6, \"power_weight\": 1001} | false"
      })
  @DisplayName("a stage picks up to 64 skills or spends up to 1000 points, with weights up to 1000")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads, StageSkills.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "core/blood_rush, 6",
    "core/vanish, 3",
    "beast/bat_form, 3",
    "core/thick_blood, 1",
    "beast/swift_prowl, 1"
  })
  @DisplayName("a power weighs the power weight and a passive the other weight, unless named")
  void weightBySkill(final String skill, final int weight) {
    final StageSkills skills =
        parse(
            "{\"points\": 16, \"power_weight\": 3,"
                + " \"weights\": {\"nightborn:core/blood_rush\": 6}}");
    final Skill data =
        ChoiceFixtures.parse(
            Skill.CODEC,
            Path.of("src/main/resources/data/nightborn/nightborn/skill/" + skill + ".json"));
    assertEquals(weight, skills.spendWeight(Identifier.of("nightborn", skill), data));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"count\": 0} | false",
        "{\"count\": 0, \"every\": false} | false",
        "{\"count\": 0, \"every\": true} | true"
      })
  @DisplayName("a stage takes every skill only when its data says so")
  void every(final String json, final boolean every) {
    assertEquals(every, parse(json).every());
  }
}
