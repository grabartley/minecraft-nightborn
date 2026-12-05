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
      return Turn.STAY;
    }
    if (now.keeperLeft()) {
      return Turn.KEEPER;
    }
    if (now.otherLeft()) {
      return Turn.OTHER;
    }
    return now.onBoss() ? Turn.STAY : Turn.BOSS;
  }

  public static int recheckTicks(final boolean busy, final int pace) {
    return busy ? 1 : pace;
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
