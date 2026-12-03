package com.grahambartley.nightborn.servant.job;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class BearingTest {

  @ParameterizedTest(name = "dx {0}, dz {1} -> {2}")
  @CsvSource({
    "0, -100, NORTH",
    "100, -100, NORTH_EAST",
    "100, 0, EAST",
    "100, 100, SOUTH_EAST",
    "0, 100, SOUTH",
    "-100, 100, SOUTH_WEST",
    "-100, 0, WEST",
    "-100, -100, NORTH_WEST",
    "30, -100, NORTH",
    "100, -30, EAST",
    "0, 0, SOUTH"
  })
  @DisplayName("north is negative z and east is positive x, as the game's compass reads")
  void of(final double dx, final double dz, final Bearing bearing) {
    assertEquals(bearing, Bearing.of(dx, dz));
  }

  @ParameterizedTest
  @EnumSource(Bearing.class)
  @DisplayName("each bearing has its own words")
  void key(final Bearing bearing) {
    assertEquals(
        "nightborn.bearing." + bearing.name().toLowerCase(java.util.Locale.ROOT),
        bearing.translationKey());
  }

  @ParameterizedTest(name = "{0},{1} to {2},{3} -> {4}, {5} blocks")
  @CsvSource({
    "0, 0, 0, -300, NORTH, 300",
    "10, 10, 130, 10, EAST, 120",
    "0, 0, 30, 40, SOUTH_EAST, 50",
    "5, 5, 5, 5, SOUTH, 0",
    "0, 0, -1, -1, NORTH_WEST, 1"
  })
  @DisplayName("from one block to another reads a bearing and a whole number of blocks on the flat")
  void between(
      final int fromX,
      final int fromZ,
      final int toX,
      final int toZ,
      final Bearing bearing,
      final int blocks) {
    final BlockPos from = new BlockPos(fromX, 64, fromZ);
    final BlockPos to = new BlockPos(toX, 90, toZ);
    assertEquals(bearing, Bearing.between(from, to));
    assertEquals(blocks, Bearing.blocks(from, to));
  }
}
