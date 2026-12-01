package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HunterRefugeTest {

  private static final BlockPos LEADER = new BlockPos(10, 64, 0);
  private static final BlockPos CAMP = new BlockPos(-40, 70, 5);

  @ParameterizedTest(name = "raiding {0}, in a party {1}, leader found {2}, camp {3}: {4}")
  @CsvSource({
    "false, false, false, true, camp",
    "false, false, true, true, camp",
    "false, false, false, false, none",
    "false, true, true, true, leader",
    "false, true, false, true, none",
    "true, true, true, true, none",
    "true, false, false, true, none"
  })
  @DisplayName(
      "a maimed hunter runs to its party's leader or, alone, to its camp, and never into the raid"
          + " it is on")
  void picks(
      final boolean raiding,
      final boolean inParty,
      final boolean leaderFound,
      final boolean hasCamp,
      final String refuge) {
    final Optional<BlockPos> expected =
        switch (refuge) {
          case "camp" -> Optional.of(CAMP);
          case "leader" -> Optional.of(LEADER);
          default -> Optional.empty();
        };
    assertEquals(
        expected,
        HunterRefuge.pick(
            raiding,
            inParty,
            leaderFound ? Optional.of(LEADER) : Optional.empty(),
            hasCamp ? Optional.of(CAMP) : Optional.empty()));
  }
}
