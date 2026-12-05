package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.mob.stage.StageSkills;
import com.grahambartley.nightborn.mob.stage.VampireStage;
import com.grahambartley.nightborn.rank.RankNeeds;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TierPointsTest {

  @ParameterizedTest(name = "tier {0} holds {1} hunter points")
  @CsvSource({"0, 0", "1, 10", "2, 45", "3, 100", "9, 0", "-1, 0"})
  void hunterPoints(final int tier, final int hunter) {
    assertEquals(hunter, TierPoints.hunter(new RankNeeds(List.of(10, 45, 100)), tier));
  }

  @ParameterizedTest(name = "a stage with {0} points gives a player-like vampire {0}")
  @CsvSource({"0", "6", "48"})
  void vampirePointsComeFromTheStage(final int points) {
    final StageSkills skills =
        new StageSkills(
            ConstantIntProvider.create(0), Map.of(), 1, false, Optional.of(points), List.of(), 1);
    assertEquals(points, TierPoints.vampire(Optional.of(stageWith(skills))));
  }

  @Test
  void aStageWithoutPointsOrNoStageGivesNone() {
    assertEquals(0, TierPoints.vampire(Optional.empty()));
    assertEquals(0, TierPoints.vampire(Optional.of(stageWith(StageSkills.NONE))));
  }

  private static VampireStage stageWith(final StageSkills skills) {
    return new VampireStage(
        1,
        1,
        VampireStage.PLAIN.body(),
        skills,
        VampireStage.PLAIN.combat(),
        VampireStage.PLAIN.look(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
  }
}
