package com.grahambartley.nightborn.boss;

public final class UntouchableSwitch {

  public enum Turn {
    STAY,
    KEEPER,
    OTHER,
    BOSS
  }

  private UntouchableSwitch() {}

  public static Turn turn(
      final boolean busy,
      final boolean onBoss,
      final boolean bossHurtable,
      final boolean onKeeper,
      final boolean targetLive,
      final boolean keeperLeft,
      final boolean otherLeft) {
    if (busy) {
      return Turn.STAY;
    }
    if (bossHurtable) {
      return onBoss ? Turn.STAY : Turn.BOSS;
    }
    if (!onBoss && targetLive) {
      return !onKeeper && keeperLeft ? Turn.KEEPER : Turn.STAY;
    }
    if (keeperLeft) {
      return Turn.KEEPER;
    }
    if (otherLeft) {
      return Turn.OTHER;
    }
    return onBoss ? Turn.STAY : Turn.BOSS;
  }
}
