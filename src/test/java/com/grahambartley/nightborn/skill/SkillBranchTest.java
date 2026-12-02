package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkillBranchTest {

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"tree\":\"vampire\"}|VAMPIRE|false|0|true|",
        "{\"tree\":\"vampire\",\"line\":true,\"order\":2}|VAMPIRE|true|2|true|",
        "{\"tree\":\"hunter\",\"order\":0}|HUNTER|false|0|true|",
        "{\"tree\":\"hunter\",\"line\":true,\"order\":3}|HUNTER|true|3|true|",
        "{\"tree\":\"vampire\",\"order\":15,\"learnable\":false}|VAMPIRE|false|15|false|",
        "{\"tree\":\"hunter\",\"rigs\":[\"nightborn:hunter\"]}|HUNTER|false|0|true|nightborn:hunter",
        "{\"tree\":\"vampire\",\"rigs\":[\"nightborn:vampire\",\"nightborn:vampire_lord\"]}"
            + "|VAMPIRE|false|0|true|nightborn:vampire nightborn:vampire_lord"
      })
  @DisplayName(
      "a branch reads its tree, whether it is a bloodline or path, its order, who may learn it"
          + " and the rigs that play its skills")
  void parses(
      final String json,
      final SkillTree tree,
      final boolean line,
      final int order,
      final boolean learnable,
      final String rigs) {
    assertEquals(
        new SkillBranch(
            tree,
            line,
            order,
            learnable,
            rigs == null ? List.of() : Arrays.stream(rigs.split(" ")).map(Identifier::of).toList()),
        SkillBranch.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{}",
        "{\"tree\":\"werewolf\"}",
        "{\"tree\":\"vampire\",\"order\":16}",
        "{\"tree\":\"vampire\",\"rigs\":\"nightborn:vampire\"}",
        "{\"tree\":\"vampire\",\"rigs\":[\"Not A Rig\"]}"
      })
  @DisplayName(
      "a branch with no tree, an unknown tree, an order out of range or bad rigs is rejected")
  void rejects(final String json) {
    assertEquals(
        false, SkillBranch.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }
}
