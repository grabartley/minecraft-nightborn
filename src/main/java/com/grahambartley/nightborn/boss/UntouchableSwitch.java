package com.grahambartley.nightborn.boss;

public final class UntouchableSwitch {

  public enum Turn {
    STAY,
    KEEPER,
    OTHER,
    BOSS
  }

  public record Situation(
      boolean busy,
      boolean onBoss,
      boolean bossHurtable,
      boolean onKeeper,
      boolean onOtherFoe,
      boolean keeperLeft,
      boolean otherLeft) {}

  private UntouchableSwitch() {}

  public static Turn turn(final Situation now) {
    if (now.busy()) {
      return Turn.STAY;
    }
    if (now.bossHurtable()) {
      return now.onBoss() ? Turn.STAY : Turn.BOSS;
    }
    if (!now.onBoss() && now.onOtherFoe()) {
      return !now.onKeeper() && now.keeperLeft() ? Turn.KEEPER : Turn.STAY;
    }
    if (now.keeperLeft()) {
      return Turn.KEEPER;
    }
    if (now.otherLeft()) {
      return Turn.OTHER;
    }
    return now.onBoss() ? Turn.STAY : Turn.BOSS;
  }

  public static boolean keepsBoss(
      final boolean bossAlive,
      final boolean onBoss,
      final boolean switched,
      final boolean onChosen,
      final boolean onKeeper,
      final boolean onArenaFoe,
      final boolean noTarget) {
    if (!bossAlive) {
      return false;
    }
    return onBoss || switched && (onChosen || onKeeper || onArenaFoe || noTarget);
  }
}
