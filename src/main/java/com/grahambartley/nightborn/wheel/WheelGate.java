package com.grahambartley.nightborn.wheel;

public final class WheelGate {

  private WheelGate() {}

  public static boolean opens(
      final boolean mainHand, final boolean keepsOwnUse, final boolean spectator) {
    return mainHand && !keepsOwnUse && !spectator;
  }

  public static boolean opensBareHanded(
      final boolean mainHand,
      final boolean emptyHand,
      final boolean sneaking,
      final boolean spectator) {
    return mainHand && emptyHand && !sneaking && !spectator;
  }
}
