package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MobClipCheckTest {

  private static final Path DATA = Path.of("src/main/resources/data/nightborn/nightborn");
  private static final Path ASSETS = Path.of("src/client/resources/assets");

  private static final Map<Identifier, SkillBranch> BRANCHES =
      Map.of(
          id("slayer"), new SkillBranch(SkillTree.HUNTER, false, 0, true, List.of(id("hunter"))),
          id("beast"),
              new SkillBranch(
                  SkillTree.VAMPIRE, false, 0, true, List.of(id("vampire"), id("vampire_lord"))),
          id("lord"),
              new SkillBranch(SkillTree.VAMPIRE, false, 0, false, List.of(id("vampire_lord"))),
          id("ghoul"), new SkillBranch(SkillTree.VAMPIRE, false, 0, true, List.of(id("ghoul"))),
          id("bare"), new SkillBranch(SkillTree.VAMPIRE, false, 0));

  private static final Map<Identifier, Set<String>> RIGS =
      Map.of(
          id("hunter"), Set.of("stake_strike", "power_thrust"),
          id("vampire"), Set.of("hiss", "leap"),
          id("vampire_lord"), Set.of("hiss", "leap", "rally_tell"));

  private static Identifier id(final String path) {
    return Identifier.of("nightborn", path);
  }

  private static Skill skill(final String branch, final String power) {
    return new Skill(
        id(branch),
        List.of(),
        id("icon"),
        0,
        0,
        Optional.empty(),
        Optional.empty(),
        List.of(SkillRank.costing(1)),
        power.isEmpty()
            ? Optional.empty()
            : Optional.of(
                SkillPower.CODEC
                    .parse(JsonOps.INSTANCE, JsonParser.parseString(power))
                    .getOrThrow()));
  }

  private static String power(final String cast, final String tell) {
    return "{\"blood\":0,\"cooldown_ticks\":0,"
        + cast
        + "\"mob\":{\"max_range\":16.0,\"tell_ticks\":10,"
        + "\"tell_sound\":\"minecraft:block.amethyst_block.chime\",\"tell_clip\":\""
        + tell
        + "\"}}";
  }

  static Stream<Arguments> cases() {
    return Stream.of(
        Arguments.of(
            "a tell and a cast the rig has",
            skill("slayer", power("\"clip\":\"power_thrust\",", "stake_strike")),
            List.of()),
        Arguments.of(
            "a cast the rig lacks",
            skill("slayer", power("\"clip\":\"power_guard\",", "stake_strike")),
            List.of(
                "nightborn:skill plays power_guard, which the nightborn:hunter rig does not have")),
        Arguments.of(
            "a tell the rig lacks",
            skill("slayer", power("\"clip\":\"power_thrust\",", "hiss")),
            List.of("nightborn:skill plays hiss, which the nightborn:hunter rig does not have")),
        Arguments.of(
            "a tell and a cast the rig lacks",
            skill("slayer", power("\"clip\":\"leap\",", "hiss")),
            List.of(
                "nightborn:skill plays hiss, which the nightborn:hunter rig does not have",
                "nightborn:skill plays leap, which the nightborn:hunter rig does not have")),
        Arguments.of(
            "one missing clip named as both tell and cast",
            skill("slayer", power("\"clip\":\"dodge\",", "dodge")),
            List.of("nightborn:skill plays dodge, which the nightborn:hunter rig does not have")),
        Arguments.of("no cast clip", skill("slayer", power("", "stake_strike")), List.of()),
        Arguments.of(
            "a power mobs never use",
            skill("slayer", "{\"blood\":0,\"cooldown_ticks\":0,\"clip\":\"leap\"}"),
            List.of()),
        Arguments.of("no power", skill("slayer", ""), List.of()),
        Arguments.of(
            "a vampire skill every rig of its branch has",
            skill("beast", power("\"clip\":\"leap\",", "hiss")),
            List.of()),
        Arguments.of(
            "a vampire skill only one rig of its branch has",
            skill("beast", power("\"clip\":\"leap\",", "rally_tell")),
            List.of(
                "nightborn:skill plays rally_tell, which the nightborn:vampire rig does not have")),
        Arguments.of(
            "a vampire skill no rig of its branch has",
            skill("beast", power("", "bat_swarm_tell")),
            List.of(
                "nightborn:skill plays bat_swarm_tell, which the nightborn:vampire rig does not"
                    + " have",
                "nightborn:skill plays bat_swarm_tell, which the nightborn:vampire_lord rig does"
                    + " not have")),
        Arguments.of(
            "a lord skill whose tell only the lord rig has",
            skill("lord", power("\"clip\":\"leap\",", "rally_tell")),
            List.of()),
        Arguments.of(
            "a lord skill the lord rig lacks",
            skill("lord", power("\"clip\":\"power_summon\",", "rally_tell")),
            List.of(
                "nightborn:skill plays power_summon, which the nightborn:vampire_lord rig does not"
                    + " have")),
        Arguments.of(
            "a branch naming a rig with no clips",
            skill("ghoul", power("", "hiss")),
            List.of("nightborn:skill plays on the nightborn:ghoul rig, which has no clips")),
        Arguments.of(
            "a branch naming no rig",
            skill("bare", power("", "hiss")),
            List.of("nightborn:skill is used by mobs, but its branch names no rig")),
        Arguments.of(
            "a branch naming no rig, for a skill mobs never use",
            skill("bare", "{\"blood\":0,\"cooldown_ticks\":0,\"clip\":\"leap\"}"),
            List.of()),
        Arguments.of(
            "a skill of an unknown branch",
            skill("lost", power("\"clip\":\"leap\",", "hiss")),
            List.of()));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("cases")
  void namesEveryClipARigLacks(final String name, final Skill skill, final List<String> problems) {
    assertEquals(
        problems,
        MobClipCheck.problems(
            Map.of(id("skill"), skill), BRANCHES, rig -> Optional.ofNullable(RIGS.get(rig))));
  }

  @Test
  void everyShippedRigHoldsEveryClipAShippedMobSkillPlays() throws IOException {
    assertEquals(
        List.of(),
        MobClipCheck.problems(
            shipped("skill", Skill.CODEC),
            shipped("skill_branch", SkillBranch.CODEC),
            rig -> RigClipFiles.clips(rig, MobClipCheckTest::clipsIn)));
  }

  private static Optional<Set<String>> clipsIn(final Identifier file) {
    final Path path = ASSETS.resolve(file.getNamespace()).resolve(file.getPath());
    if (!Files.exists(path)) {
      return Optional.empty();
    }
    try {
      return Optional.of(
          JsonParser.parseString(Files.readString(path))
              .getAsJsonObject()
              .getAsJsonObject("animations")
              .keySet());
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static <T> Map<Identifier, T> shipped(final String folder, final Codec<T> codec)
      throws IOException {
    final Path root = DATA.resolve(folder);
    final Map<Identifier, T> found = new HashMap<>();
    try (Stream<Path> files = Files.walk(root)) {
      for (final Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
        final JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        final String path = root.relativize(file).toString().replace('\\', '/');
        found.put(
            id(path.substring(0, path.length() - ".json".length())),
            codec.parse(JsonOps.INSTANCE, json).getOrThrow());
      }
    }
    return found;
  }
}
