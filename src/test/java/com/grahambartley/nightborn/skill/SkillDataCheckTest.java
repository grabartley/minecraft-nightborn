package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SkillDataCheckTest {

  static Identifier id(final String path) {
    return Identifier.of("nightborn", path);
  }

  static Skill skill(final String branch, final int column, final int row, final String... needs) {
    return new Skill(
        id(branch),
        Stream.of(needs).map(SkillDataCheckTest::id).toList(),
        id("icon"),
        column,
        row,
        Optional.empty(),
        Optional.empty(),
        List.of(SkillRank.costing(1)),
        Optional.empty());
  }

  static Skill power(final String branch, final String needs) {
    return new Skill(
        id(branch),
        List.of(),
        id("icon"),
        0,
        0,
        Optional.empty(),
        Optional.empty(),
        List.of(SkillRank.costing(1)),
        Optional.of(
            SkillPower.CODEC
                .parse(
                    JsonOps.INSTANCE,
                    JsonParser.parseString(
                        "{\"blood\":0,\"cooldown_ticks\":0,\"needs\":" + needs + "}"))
                .getOrThrow()));
  }

  static Skill mobPower(final String branch) {
    return new Skill(
        id(branch),
        List.of(),
        id("icon"),
        0,
        0,
        Optional.empty(),
        Optional.empty(),
        List.of(SkillRank.costing(1)),
        Optional.of(
            SkillPower.CODEC
                .parse(
                    JsonOps.INSTANCE,
                    JsonParser.parseString(
                        "{\"blood\":0,\"cooldown_ticks\":0,\"mob\":{\"max_range\":16.0,"
                            + "\"tell_ticks\":10,\"tell_sound\":\"minecraft:block.bell.use\","
                            + "\"tell_clip\":\"hiss\"}}"))
                .getOrThrow()));
  }

  static final Map<Identifier, SkillBranch> BRANCHES =
      Map.of(
          id("core"), new SkillBranch(SkillTree.VAMPIRE, false, 0),
          id("tracking"), new SkillBranch(SkillTree.HUNTER, false, 0),
          id("beast"), new SkillBranch(SkillTree.VAMPIRE, false, 0, true, List.of(id("vampire"))));

  static Stream<Arguments> cases() {
    return Stream.of(
        Arguments.of(
            "a clean tree",
            Map.of(id("core/a"), skill("core", 0, 0), id("core/b"), skill("core", 1, 1, "core/a")),
            List.of()),
        Arguments.of(
            "an unknown branch",
            Map.of(id("x/a"), skill("x", 0, 0)),
            List.of("nightborn:x/a is in unknown branch nightborn:x")),
        Arguments.of(
            "an unknown requirement",
            Map.of(id("core/a"), skill("core", 0, 0, "core/ghost")),
            List.of("nightborn:core/a needs unknown skill nightborn:core/ghost")),
        Arguments.of(
            "an unknown requirement on a skill further right",
            Map.of(
                id("core/a"), skill("core", 0, 0),
                id("core/b"), skill("core", 0, 1, "core/a", "core/ghost")),
            List.of("nightborn:core/b needs unknown skill nightborn:core/ghost")),
        Arguments.of(
            "a skill needing itself",
            Map.of(id("core/a"), skill("core", 0, 0, "core/a")),
            List.of("nightborn:core/a needs itself")),
        Arguments.of(
            "a requirement from the other tree",
            Map.of(
                id("core/a"),
                skill("core", 0, 0, "tracking/a"),
                id("tracking/a"),
                skill("tracking", 0, 0)),
            List.of("nightborn:core/a needs nightborn:tracking/a from another tree")),
        Arguments.of(
            "a skill further right than what it needs",
            Map.of(id("core/a"), skill("core", 0, 0), id("core/b"), skill("core", 0, 2, "core/a")),
            List.of(
                "nightborn:core/b is at row 2, but the deepest skill it needs puts it at row 1")),
        Arguments.of(
            "a skill level with what it needs",
            Map.of(id("core/a"), skill("core", 0, 0), id("core/b"), skill("core", 1, 0, "core/a")),
            List.of(
                "nightborn:core/b is at row 0, but the deepest skill it needs puts it at row 1")),
        Arguments.of(
            "a first skill away from the left edge",
            Map.of(id("core/a"), skill("core", 0, 1)),
            List.of(
                "nightborn:core/a is at row 1, but the deepest skill it needs puts it at row 0")),
        Arguments.of(
            "a loop of requirements",
            Map.of(
                id("core/a"), skill("core", 0, 0, "core/b"),
                id("core/b"), skill("core", 1, 1, "core/a")),
            List.of(
                "nightborn:core/a is at row 0, but the deepest skill it needs puts it at row 2",
                "nightborn:core/a needs itself through a loop of requirements",
                "nightborn:core/b needs itself through a loop of requirements")),
        Arguments.of(
            "two skills in one place",
            Map.of(id("core/a"), skill("core", 1, 0), id("core/b"), skill("core", 1, 0)),
            List.of(
                "nightborn:core/b shares its place in nightborn:core 1,0 with nightborn:core/a")),
        Arguments.of(
            "one skill fanning out to several",
            Map.of(
                id("core/a"), skill("core", 1, 0),
                id("core/b"), skill("core", 0, 1, "core/a"),
                id("core/c"), skill("core", 2, 1, "core/a"),
                id("core/d"), skill("core", 1, 2, "core/b", "core/c")),
            List.of()),
        Arguments.of(
            "a long line along an empty lane",
            Map.of(
                id("core/a"), skill("core", 0, 0),
                id("core/c"), skill("core", 1, 1, "core/a"),
                id("core/d"), skill("core", 1, 2, "core/c"),
                id("core/e"), skill("core", 0, 3, "core/a", "core/d")),
            List.of()),
        Arguments.of(
            "a skill sitting on a long line",
            Map.of(
                id("core/a"), skill("core", 0, 0),
                id("core/c"), skill("core", 1, 1, "core/a"),
                id("core/d"), skill("core", 1, 2, "core/c"),
                id("core/e"), skill("core", 0, 3, "core/a", "core/d"),
                id("core/x"), skill("core", 0, 1, "core/a")),
            List.of("nightborn:core/x sits on the line from nightborn:core/a to nightborn:core/e")),
        Arguments.of(
            "two unrelated lines crossing",
            Map.of(
                id("core/a"), skill("core", 0, 0),
                id("core/b"), skill("core", 1, 0),
                id("core/c"), skill("core", 1, 1, "core/a"),
                id("core/d"), skill("core", 0, 1, "core/b")),
            List.of(
                "the line from nightborn:core/a to nightborn:core/c touches the line from"
                    + " nightborn:core/b to nightborn:core/d")),
        Arguments.of(
            "a long line crossing another skill's line",
            Map.of(
                id("core/a"), skill("core", 2, 0),
                id("core/b"), skill("core", 4, 1, "core/a"),
                id("core/c"), skill("core", 4, 2, "core/b"),
                id("core/m"), skill("core", 1, 0),
                id("core/p"), skill("core", 1, 1, "core/m"),
                id("core/q"), skill("core", 3, 2, "core/p"),
                id("core/z"), skill("core", 2, 3, "core/a", "core/c")),
            List.of(
                "the line from nightborn:core/p to nightborn:core/q touches the line from"
                    + " nightborn:core/a to nightborn:core/z")),
        Arguments.of(
            "skills and lines in other branches never block or touch a line",
            Map.of(
                id("core/a"), skill("core", 0, 0),
                id("core/c"), skill("core", 1, 1, "core/a"),
                id("core/e"), skill("core", 0, 2, "core/a", "core/c"),
                id("tracking/m"), skill("tracking", 1, 0),
                id("tracking/x"), skill("tracking", 0, 1, "tracking/m")),
            List.of()),
        Arguments.of(
            "a vampire power that works through the eyes",
            Map.of(id("core/gaze"), power("core", "[\"eyes\"]")),
            List.of()),
        Arguments.of(
            "a hunter power that needs nothing of the head",
            Map.of(id("tracking/shot"), power("tracking", "[]")),
            List.of()),
        Arguments.of(
            "a mob power in a branch that names a rig",
            Map.of(id("beast/hiss"), mobPower("beast")),
            List.of()),
        Arguments.of(
            "a mob power in a branch that names no rig",
            Map.of(id("core/hiss"), mobPower("core")),
            List.of("nightborn:core/hiss is used by mobs, but its branch names no rig")),
        Arguments.of(
            "a hunter power that claims to need the voice",
            Map.of(id("tracking/shout"), power("tracking", "[\"voice\"]")),
            List.of(
                "nightborn:tracking/shout says what its power needs a head for, but only a"
                    + " vampire lives on without one")));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("cases")
  @DisplayName("bad skill data is reported clearly when the server starts")
  void reports(
      final String name, final Map<Identifier, Skill> skills, final List<String> problems) {
    assertEquals(problems, SkillDataCheck.problems(new HashMap<>(skills), BRANCHES));
  }
}
