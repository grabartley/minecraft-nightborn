package com.grahambartley.nightborn.guild.build;

import static com.grahambartley.nightborn.guild.build.HunterBuildFixtures.id;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.guild.raiding.RaidLeader;
import com.grahambartley.nightborn.mob.brain.Disposition;
import com.grahambartley.nightborn.mob.brain.Sharpness;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HunterBuildCheckTest {

  private static final Set<Identifier> RANKS =
      Set.of(id("initiate"), id("hunter"), id("veteran"), id("master"));
  private static final Set<Identifier> HUNTER_SKILLS =
      HunterBuildFixtures.treeOf(HunterBuildFixtures.hunterBranches());
  private static final Set<Identifier> PATHS =
      Set.of(id("faithful"), id("seeker"), id("slayer"), id("trapper"));
  private static final Set<Identifier> KITS =
      Set.of(
          id("slayer"),
          id("faithful"),
          id("trapper"),
          id("seeker"),
          id("master"),
          id("raid_leader"));
  private static final Map<Identifier, Integer> MASTER_KITS = Map.of(id("master"), 1);

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"hunter"})
  @DisplayName("the shipped build names only ranks, kits and skills that exist")
  void shippedIsClean(final String build) {
    assertEquals(
        List.of(),
        HunterBuildCheck.problems(HunterBuildFixtures.build(), RANKS, HUNTER_SKILLS, PATHS, KITS));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "baron, master, seeker, slayer/quick_shot, rank weight names nightborn:baron",
    "master, baron, seeker, slayer/quick_shot, think ticks name nightborn:baron",
    "master, master, sling, slayer/quick_shot, kit leanings name nightborn:sling",
    "master, master, seeker, slayer/fireball, nightborn:seeker leans toward nightborn:slayer"
        + "/fireball",
    "master, master, seeker, core/blood_rush, nightborn:seeker leans toward nightborn:core"
        + "/blood_rush"
  })
  @DisplayName("a build that names something unknown is reported")
  void reportsUnknownNames(
      final String weighted,
      final String thinking,
      final String kit,
      final String skill,
      final String problem) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(id(weighted), 1),
            Map.of(id(thinking), 30),
            Map.of(),
            0,
            1,
            1,
            Map.of(id(kit), Map.of(id(skill), 4)),
            Map.of(),
            Map.of(),
            0,
            1200,
            0,
            MASTER_KITS,
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    final List<String> problems =
        HunterBuildCheck.problems(build, RANKS, HUNTER_SKILLS, PATHS, KITS);
    assertEquals(1, problems.size(), problems.toString());
    assertEquals(true, problems.getFirst().startsWith(problem), problems.toString());
  }

  @ParameterizedTest(name = "weight {0}")
  @ValueSource(ints = {0})
  @DisplayName("a build where no rank can be rolled is reported")
  void reportsNoRollableRank(final int weight) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(id("master"), weight),
            Map.of(),
            Map.of(),
            0,
            1,
            1,
            Map.of(),
            Map.of(),
            Map.of(),
            0,
            1200,
            0,
            MASTER_KITS,
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    assertEquals(
        List.of("no rank has a weight above zero"),
        HunterBuildCheck.problems(build, RANKS, Set.of(), PATHS, KITS));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "nightborn:elder, veteran, 0",
    "nightborn:elder, baron, 1",
    "nightborn:veteran, master, 0"
  })
  @DisplayName("a raiding party or veteran that names an unknown rank is reported")
  void reportsUnknownRankNames(final String owner, final String rank, final int problems) {
    assertEquals(problems, HunterBuildCheck.unknownRanks(owner, Set.of(id(rank)), RANKS).size());
  }

  @ParameterizedTest(name = "core weight {0}, path weight {1}: reported {2}")
  @CsvSource({"0, 0, true", "1, 0, false", "0, 1, false", "2, 3, false"})
  @DisplayName("a build that weighs neither core nor path skills is reported")
  void reportsNoBaseWeight(final int core, final int path, final boolean reported) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(id("master"), 1),
            Map.of(),
            Map.of(),
            0,
            core,
            path,
            Map.of(),
            Map.of(),
            Map.of(),
            0,
            1200,
            0,
            MASTER_KITS,
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    assertEquals(
        reported ? 1 : 0,
        HunterBuildCheck.problems(build, RANKS, HUNTER_SKILLS, PATHS, KITS).size());
  }

  @ParameterizedTest(name = "master kits {0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "master=1 | ''",
        "master=0 | no Guild Master kit has a weight above zero",
        "'' | no Guild Master kit has a weight above zero",
        "master=1,sling=2 | master kits name nightborn:sling",
        "slayer=1,faithful=3 | ''"
      })
  @DisplayName("a build whose Guild Master kits are missing or unknown is reported")
  void reportsMasterKits(final String kits, final String problem) {
    final Map<Identifier, Integer> masterKits =
        kits.isEmpty()
            ? Map.of()
            : Arrays.stream(kits.split(","))
                .map(entry -> entry.split("="))
                .collect(
                    Collectors.toMap(entry -> id(entry[0]), entry -> Integer.parseInt(entry[1])));
    final HunterBuild build =
        new HunterBuild(
            Map.of(id("master"), 1),
            Map.of(),
            Map.of(),
            0,
            1,
            1,
            Map.of(),
            Map.of(),
            Map.of(),
            0,
            1200,
            0,
            masterKits,
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    final List<String> problems =
        HunterBuildCheck.problems(build, RANKS, HUNTER_SKILLS, PATHS, KITS);
    assertEquals(problem.isEmpty() ? 0 : 1, problems.size(), problems.toString());
    assertEquals(
        true, problem.isEmpty() || problems.getFirst().startsWith(problem), problems.toString());
  }

  @ParameterizedTest(name = "sharpness for {0}, disposition for {1}")
  @CsvSource({
    "master, seeker, ''",
    "baron, seeker, sharpness name nightborn:baron",
    "master, sling, kit dispositions name nightborn:sling"
  })
  @DisplayName("a sharpness for an unknown rank or a disposition for an unknown kit is reported")
  void reportsUnknownMindNames(final String rank, final String kit, final String problem) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(id("master"), 1),
            Map.of(),
            Map.of(id(rank), Sharpness.KEEN),
            0,
            1,
            1,
            Map.of(),
            Map.of(),
            Map.of(id(kit), Disposition.EVEN),
            0,
            1200,
            0,
            MASTER_KITS,
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    final List<String> problems = HunterBuildCheck.problems(build, RANKS, Set.of(), PATHS, KITS);
    assertEquals(problem.isEmpty() ? 0 : 1, problems.size(), problems.toString());
    problems.forEach(line -> assertEquals(true, line.startsWith(problem), line));
  }

  @ParameterizedTest(name = "crucifix for {0}: {1}")
  @CsvSource({"veteran, ''", "baron, crucifixes name nightborn:baron"})
  @DisplayName("a crucifix for an unknown rank is reported")
  void reportsUnknownCrucifixRanks(final String rank, final String problem) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(id("master"), 1),
            Map.of(),
            Map.of(),
            0,
            1,
            1,
            Map.of(),
            Map.of(id(rank), id("silver_crucifix")),
            Map.of(),
            0,
            1200,
            0,
            MASTER_KITS,
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    final List<String> problems = HunterBuildCheck.problems(build, RANKS, Set.of(), PATHS, KITS);
    assertEquals(problem.isEmpty() ? 0 : 1, problems.size(), problems.toString());
    assertEquals(
        true, problem.isEmpty() || problems.getFirst().startsWith(problem), problems.toString());
  }

  @ParameterizedTest(name = "master paths {0}: {1}")
  @CsvSource({"faithful;slayer, ''", "faithful;beast, master paths name nightborn:beast"})
  @DisplayName("a Guild Master path that is not a hunter path is reported")
  void reportsUnknownMasterPaths(final String paths, final String problem) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(id("master"), 1),
            Map.of(),
            Map.of(),
            0,
            1,
            1,
            Map.of(),
            Map.of(),
            Map.of(),
            0,
            1200,
            0,
            MASTER_KITS,
            Map.of(),
            Arrays.stream(paths.split(";")).map(HunterBuildFixtures::id).toList(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    final List<String> problems = HunterBuildCheck.problems(build, RANKS, Set.of(), PATHS, KITS);
    assertEquals(problem.isEmpty() ? 0 : 1, problems.size(), problems.toString());
    assertEquals(
        true, problem.isEmpty() || problems.getFirst().startsWith(problem), problems.toString());
  }

  @ParameterizedTest(name = "minds for {0}: {1}")
  @CsvSource({"seeker, ''", "sling, kit minds name nightborn:sling"})
  @DisplayName("a mind for an unknown kit is reported")
  void reportsUnknownKitMinds(final String kit, final String problem) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(id("master"), 1),
            Map.of(),
            Map.of(),
            0,
            1,
            1,
            Map.of(),
            Map.of(),
            Map.of(),
            0,
            1200,
            0,
            MASTER_KITS,
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(id(kit), new KitMind(Optional.of(20), Optional.empty(), Optional.of(0))),
            HunterDefence.PLAIN);
    final List<String> problems = HunterBuildCheck.problems(build, RANKS, Set.of(), PATHS, KITS);
    assertEquals(problem.isEmpty() ? 0 : 1, problems.size(), problems.toString());
    problems.forEach(line -> assertEquals(true, line.startsWith(problem), line));
  }

  @ParameterizedTest(name = "leader {0} of rank {1}, master kits {2}: {3}")
  @CsvSource(
      delimiter = '|',
      value = {
        "seeker | master | seeker | ''",
        "sling | master | seeker | elder leader names kit nightborn:sling",
        "seeker | baron | seeker | elder leader names rank nightborn:baron",
        "seeker | master | slayer | elder leader carries nightborn:seeker"
      })
  @DisplayName("a raid leader must name a known rank and a kit a Master takes up")
  void reportsBadLeaders(
      final String kit, final String rank, final String masterKit, final String problem) {
    final List<String> problems =
        HunterBuildCheck.leaderProblems(
            "elder", new RaidLeader(id(kit), id(rank)), RANKS, KITS, Set.of(id(masterKit)));
    assertEquals(problem.isEmpty() ? 0 : 1, problems.size(), problems.toString());
    problems.forEach(line -> assertEquals(true, line.startsWith(problem), line));
  }
}
