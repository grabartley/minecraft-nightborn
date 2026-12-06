package com.grahambartley.nightborn.gun;

public final class PelletFalloff {

  static final double QUARTER = 0.25;

  private PelletFalloff() {}

  public static double share(
      final double distance, final int trueBlocks, final int quarterBlocks, final int spentBlocks) {
    if (distance <= trueBlocks) {
      return 1.0;
    }
    if (distance >= spentBlocks) {
      return 0.0;
    }
    if (distance <= quarterBlocks) {
      return 1.0 - (1.0 - QUARTER) * (distance - trueBlocks) / (quarterBlocks - trueBlocks);
    }
    return QUARTER * (spentBlocks - distance) / (spentBlocks - quarterBlocks);
  }
}
