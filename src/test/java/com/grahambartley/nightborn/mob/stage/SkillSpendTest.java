package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillBranch;
import com.grahambartley.nightborn.skill.SkillPower;
import com.grahambartley.nightborn.skill.TreeProgress;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.DoubleSupplier;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SkillSpendTest {

  private static final Path DATA = Path.of("src/main/resources/data/nightborn/nightborn");
  private static final Identifier THICK_BLOOD = Identifier.of("nightborn", "core/thick_blood");
  private static final List<String> STAGES = List.of("fledgling", "adult", "elder", "ancient");

  private static final Map<Identifier, Skill> SKILLS = load("skill", Skill.CODEC);
  private static final Map<Identifier, SkillBranch> BRANCHES =
      load("skill_branch", SkillBranch.CODEC);
  private static final Map<Identifier, VampireStage> STAGE_DATA =
      load("vampire_stage", VampireStage.CODEC);

  static Stream<Arguments> stagesAndSeeds() {
    return STAGES.stream()
        .flatMap(stage -> Stream.of(1L, 2L, 3L, 4L, 5L, 6L).map(seed -> Arguments.of(stage, seed)));
  }

  @ParameterizedTest(name = "{0}, seed {1}")
  @MethodSource("stagesAndSeeds")
  @DisplayName("a vampire mob spends its stage's points as a player would, and no further")
  void spendsLikeAPlayer(final String name, final long seed) {
    final VampireStage stage = stage(name);
    final int points = stage.skills().points().orElseThrow();
    final TreeProgress progress = spend(TreeProgress.EMPTY, stage, new Random(seed)::nextDouble);

    assertTrue(progress.spent() <= points, "never spends more than its points");
    assertEquals(points, progress.earned());
    assertTrue(progress.lines().size() <= 2, "never holds a third bloodline");
    for (final Identifier owned : progress.ownedInOrder()) {
      final Skill skill = SKILLS.get(owned);
      assertTrue(
          !BRANCHES.get(skill.branch()).line() || progress.lines().contains(skill.branch()),
          owned + " is from a bloodline it chose");
      assertTrue(
          StageGate.open(StageGate.needed(STAGE_DATA, skill), stage.rank()),
          owned + " is open to a " + name);
      assertFalse(
          skill.power().filter(SkillPower::mobsNeverUse).isPresent(),
          owned + " is a power mobs never use");
    }
    assertTrue(progress.owns(THICK_BLOOD), "Thick Blood comes first");
    for (final Identifier line : progress.lines()) {
      assertTrue(
          progress.ownedInOrder().stream()
              .anyMatch(
                  id ->
                      SKILLS.get(id).branch().equals(line) && SKILLS.get(id).requires().isEmpty()),
          "it holds the first skill of " + line);
    }
    final Map<Identifier, Skill> tree = SkillSpend.buyable(SKILLS, BRANCHES);
    assertTrue(
        tree.keySet().stream()
            .noneMatch(
                id ->
                    SkillSpend.allowed(
                        progress, id, tree, BRANCHES, progress.lines(), reached(stage))),
        "it stops only when nothing more can be bought");
  }

  static LongStream seeds() {
    return LongStream.rangeClosed(1, 200);
  }

  @ParameterizedTest(name = "seed {0}")
  @MethodSource("seeds")
  @DisplayName("an ancient always holds at least four powers")
  void anAncientHoldsFourPowers(final long seed) {
    final TreeProgress progress =
        spend(TreeProgress.EMPTY, stage("ancient"), new Random(seed)::nextDouble);
    assertTrue(progress.ownedInOrder().stream().filter(id -> SKILLS.get(id).active()).count() >= 4);
  }

  @ParameterizedTest(name = "{0} grown into {1}")
  @CsvSource({"fledgling, adult", "adult, elder", "elder, ancient", "fledgling, ancient"})
  @DisplayName("a vampire mob that grows keeps what it held and buys up to its new points")
  void topsUpWhenItGrows(final String from, final String to) {
    final TreeProgress held = spend(TreeProgress.EMPTY, stage(from), new Random(7)::nextDouble);
    final TreeProgress grown = spend(held, stage(to), new Random(8)::nextDouble);

    assertTrue(grown.bought().containsAll(held.bought()), "nothing it held is lost");
    assertEquals(held.lines(), grown.lines().subList(0, held.lines().size()));
    assertEquals(stage(to).skills().points().orElseThrow(), grown.earned());
    assertTrue(grown.spent() > held.spent(), "it buys more");
  }

  @ParameterizedTest(name = "held {0}, rolls {1} -> {2}")
  @CsvSource({
    "'', 0.0, 'nightborn:beast nightborn:noble'",
    "'', 0.99, 'nightborn:occult nightborn:noble'",
    "nightborn:noble, 0.0, 'nightborn:noble nightborn:beast'",
    "'nightborn:noble nightborn:occult', 0.5, 'nightborn:noble nightborn:occult'"
  })
  @DisplayName("a vampire mob keeps the bloodlines it has and picks the rest at random")
  void picksTwoBloodlines(final String held, final double roll, final String expected) {
    assertEquals(
        ids(expected),
        SkillSpend.lines(ids(held), SkillSpend.buyable(SKILLS, BRANCHES), BRANCHES, () -> roll));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "nightborn:core/thick_blood, true",
    "nightborn:beast/bat_form, true",
    "nightborn:beast/hear_heartbeats, false",
    "nightborn:noble/glamour, false",
    "nightborn:hunter/tracking, false"
  })
  @DisplayName("only vampire skills a mob would use are bought")
  void buyable(final String skill, final boolean buyable) {
    assertEquals(buyable, SkillSpend.buyable(SKILLS, BRANCHES).containsKey(Identifier.of(skill)));
  }

  private static TreeProgress spend(
      final TreeProgress start, final VampireStage stage, final DoubleSupplier rolls) {
    return SkillSpend.spend(
        start,
        SKILLS,
        BRANCHES,
        stage.skills(),
        stage.skills().points().orElseThrow(),
        reached(stage),
        rolls);
  }

  private static java.util.function.Predicate<Skill> reached(final VampireStage stage) {
    return skill -> StageGate.open(StageGate.needed(STAGE_DATA, skill), stage.rank());
  }

  private static VampireStage stage(final String name) {
    return STAGE_DATA.get(Identifier.of("nightborn", name));
  }

  private static List<Identifier> ids(final String spaced) {
    return spaced.isBlank() ? List.of() : Stream.of(spaced.split(" ")).map(Identifier::of).toList();
  }

  private static <T> Map<Identifier, T> load(final String folder, final Codec<T> codec) {
    final Path root = DATA.resolve(folder);
    final Map<Identifier, T> loaded = new HashMap<>();
    try (Stream<Path> files = Files.walk(root)) {
      for (final Path file : files.filter(f -> f.toString().endsWith(".json")).toList()) {
        final String path = root.relativize(file).toString().replace('\\', '/');
        loaded.put(
            Identifier.of("nightborn", path.substring(0, path.length() - ".json".length())),
            codec
                .parse(JsonOps.INSTANCE, JsonParser.parseString(Files.readString(file)))
                .getOrThrow());
      }
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    return loaded;
  }
}
