package com.grahambartley.nightborn.mob.stage;

import static com.grahambartley.nightborn.mob.stage.StageFixtures.NOBLE;
import static com.grahambartley.nightborn.mob.stage.StageFixtures.NOBLE_BLOOD;
import static com.grahambartley.nightborn.mob.stage.StageFixtures.RUSH;
import static com.grahambartley.nightborn.mob.stage.StageFixtures.THICK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.skill.TreeProgress;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VampireStagingTest {

  static Stream<Arguments> learned() {
    return Stream.of(
        Arguments.of(List.of(), 0, List.of()),
        Arguments.of(List.of(THICK), 1, List.of()),
        Arguments.of(List.of(THICK, RUSH), 3, List.of()),
        Arguments.of(List.of(THICK, NOBLE_BLOOD, RUSH), 4, List.of(NOBLE)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("learned")
  @DisplayName("a vampire mob holds its picks as bought skills, with every point spent")
  void learned(final List<Identifier> picks, final int spent, final List<Identifier> bloodlines) {
    final TreeProgress progress =
        VampireStaging.learned(picks, StageFixtures.SKILLS, StageFixtures.BRANCHES);
    assertEquals(picks, progress.ownedInOrder());
    assertEquals(spent, progress.spent());
    assertEquals(0, progress.free());
    assertEquals(bloodlines, progress.lines());
  }

  @ParameterizedTest(name = "points {0}")
  @CsvSource({"0", "1", "3", "4", "9"})
  @DisplayName("a stage with points spends up to them, and keeps what the mob held")
  void topUpSpends(final int points) {
    final TreeProgress held =
        VampireStaging.learned(List.of(THICK), StageFixtures.SKILLS, StageFixtures.BRANCHES);
    final TreeProgress topped =
        VampireStaging.topUp(
            held,
            StageFixtures.SKILLS,
            StageFixtures.BRANCHES,
            withPoints(points),
            skill -> true,
            () -> 0.0);
    assertTrue(topped.bought().containsAll(held.bought()));
    assertEquals(Math.max(held.earned(), points), topped.earned());
    assertTrue(topped.spent() <= Math.max(held.spent(), points));
  }

  @ParameterizedTest(name = "from rank {0} to {1}: kept {2}")
  @CsvSource({"0, 1, true", "1, 1, true", "2, 3, true", "3, 1, false", "1, 0, false"})
  @DisplayName(
      "a mob keeps its skills when it grows or stays, and starts again when it is set lower")
  void keptOnlyWhenNotLower(final int from, final int to, final boolean kept) {
    final TreeProgress held =
        VampireStaging.learned(List.of(THICK), StageFixtures.SKILLS, StageFixtures.BRANCHES);
    assertEquals(kept ? held : TreeProgress.EMPTY, VampireStaging.kept(held, from, to));
  }

  @ParameterizedTest(name = "every {0}")
  @CsvSource({"false", "true"})
  @DisplayName(
      "a stage without points, as the lord's and the Eldest's, leaves a mob's skills alone")
  void topUpLeavesCountedStagesAlone(final boolean every) {
    final TreeProgress held =
        VampireStaging.learned(List.of(THICK), StageFixtures.SKILLS, StageFixtures.BRANCHES);
    final VampireStage counted =
        withSkills(
            new StageSkills(
                ConstantIntProvider.create(2), Map.of(), 1, every, Optional.empty(), List.of(), 1));
    assertEquals(
        held,
        VampireStaging.topUp(
            held, StageFixtures.SKILLS, StageFixtures.BRANCHES, counted, skill -> true, () -> 0.0));
  }

  private static VampireStage withPoints(final int points) {
    return withSkills(
        new StageSkills(
            ConstantIntProvider.create(0),
            Map.of(),
            1,
            false,
            Optional.of(points),
            List.of(THICK),
            3));
  }

  private static VampireStage withSkills(final StageSkills skills) {
    return new VampireStage(
        2,
        1,
        StageBody.SAME,
        skills,
        StageCombat.PLAIN,
        StageLook.PLAIN,
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
  }

  @ParameterizedTest(name = "\"{0}\" reads as {1}")
  @CsvSource({
    "'', nightborn:none",
    "'  ', nightborn:none",
    "'Bad Id', nightborn:none",
    "nightborn:elder, nightborn:elder",
    "nightborn:ancient, nightborn:ancient"
  })
  @DisplayName("a saved stage reads back, and a blank or broken one reads as no stage")
  void parse(final String saved, final String id) {
    assertEquals(Identifier.of(id), VampireStaging.parse(saved));
  }
}
