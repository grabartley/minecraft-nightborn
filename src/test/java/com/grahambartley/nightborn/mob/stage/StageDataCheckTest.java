package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.skill.SkillTree;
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
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class StageDataCheckTest {

  private static final Identifier ELDER = Identifier.of("nightborn", "elder");

  private static VampireStage elder(final int count, final Map<Identifier, Integer> weights) {
    return new VampireStage(
        2,
        10,
        StageBody.SAME,
        new StageSkills(ConstantIntProvider.create(count), weights, 1),
        StageCombat.PLAIN,
        StageLook.PLAIN,
        Optional.empty(),
        Optional.empty(),
        Optional.of(StageFixtures.age("elder")));
  }

  private static VampireStage spender(final List<Identifier> opening) {
    return new VampireStage(
        2,
        10,
        StageBody.SAME,
        new StageSkills(
            ConstantIntProvider.create(0), Map.of(), 1, false, Optional.of(30), opening, 3),
        StageCombat.PLAIN,
        StageLook.PLAIN,
        Optional.empty(),
        Optional.empty(),
        Optional.of(StageFixtures.age("elder")));
  }

  static Stream<Arguments> stages() {
    return Stream.of(
        Arguments.of(
            "good stages", Map.of(ELDER, elder(3, Map.of(StageFixtures.RUSH, 4))), List.of()),
        Arguments.of("no stages", Map.of(), List.of("there are no vampire stages")),
        Arguments.of(
            "no weight",
            Map.of(
                ELDER,
                new VampireStage(
                    2,
                    0,
                    StageBody.SAME,
                    new StageSkills(ConstantIntProvider.create(1), Map.of(), 1),
                    StageCombat.PLAIN,
                    StageLook.PLAIN,
                    Optional.empty(),
                    Optional.empty(),
                    Optional.of(StageFixtures.age("elder")))),
            List.of("no vampire stage has any weight")),
        Arguments.of(
            "a skill outside the tree",
            Map.of(ELDER, elder(1, Map.of(StageFixtures.FAITH, 3))),
            List.of("nightborn:elder weighs nightborn:hunter/faith, which is not a vampire skill")),
        Arguments.of(
            "a stage spending points with a good opening",
            Map.of(ELDER, spender(List.of(StageFixtures.THICK))),
            List.of()),
        Arguments.of(
            "a player stage with no skills",
            Map.of(ELDER, elder(0, Map.of())),
            List.of(
                "nightborn:elder is a stage players reach but gives its vampire mobs no skills")),
        Arguments.of(
            "a stage with both a count and points",
            Map.of(
                ELDER,
                new VampireStage(
                    2,
                    10,
                    StageBody.SAME,
                    new StageSkills(
                        ConstantIntProvider.create(2),
                        Map.of(),
                        1,
                        false,
                        Optional.of(30),
                        List.of(),
                        3),
                    StageCombat.PLAIN,
                    StageLook.PLAIN,
                    Optional.empty(),
                    Optional.empty(),
                    Optional.of(StageFixtures.age("elder")))),
            List.of(
                "nightborn:elder sets both a skill count and skill points, and only points count")),
        Arguments.of(
            "an opening mobs never buy",
            Map.of(ELDER, spender(List.of(StageFixtures.RALLY))),
            List.of("nightborn:elder opens with nightborn:lord/rally, which mobs never buy")),
        Arguments.of(
            "a stage that spends points but weighs nothing",
            Map.of(
                ELDER,
                new VampireStage(
                    2,
                    10,
                    StageBody.SAME,
                    new StageSkills(
                        ConstantIntProvider.create(0),
                        Map.of(),
                        0,
                        false,
                        Optional.of(30),
                        List.of(),
                        0),
                    StageCombat.PLAIN,
                    StageLook.PLAIN,
                    Optional.empty(),
                    Optional.empty(),
                    Optional.of(StageFixtures.age("elder")))),
            List.of("nightborn:elder spends points but weighs every skill at 0")),
        Arguments.of(
            "an opening outside the tree",
            Map.of(ELDER, spender(List.of(StageFixtures.FAITH))),
            List.of(
                "nightborn:elder opens with nightborn:hunter/faith, which is not a vampire skill")),
        Arguments.of(
            "a stage wanting every skill",
            Map.of(ELDER, elder(4, Map.of())),
            List.of("nightborn:elder may want every vampire skill, which only the Eldest has")),
        Arguments.of(
            "a stage that takes every skill on purpose",
            Map.of(
                ELDER,
                new VampireStage(
                    5,
                    1,
                    StageBody.SAME,
                    new StageSkills(
                        ConstantIntProvider.create(0),
                        Map.of(),
                        1,
                        true,
                        Optional.empty(),
                        List.of(),
                        1),
                    StageCombat.PLAIN,
                    StageLook.PLAIN,
                    Optional.empty(),
                    Optional.empty(),
                    Optional.of(StageFixtures.age("eldest")))),
            List.of()),
        Arguments.of(
            "no stage a player can be",
            Map.of(
                ELDER,
                new VampireStage(
                    2,
                    10,
                    StageBody.SAME,
                    new StageSkills(ConstantIntProvider.create(1), Map.of(), 1),
                    StageCombat.PLAIN,
                    StageLook.PLAIN,
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty())),
            List.of("no vampire stage is open to players")));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("stages")
  @DisplayName("stage data raises a problem for each thing a data pack got wrong")
  void problems(
      final String name, final Map<Identifier, VampireStage> stages, final List<String> problems) {
    assertEquals(
        problems,
        StageDataCheck.problems(
            stages,
            SkillPicks.ofTree(StageFixtures.SKILLS, StageFixtures.BRANCHES, SkillTree.VAMPIRE),
            StageFixtures.BRANCHES));
  }
}
