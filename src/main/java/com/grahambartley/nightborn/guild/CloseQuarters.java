package com.grahambartley.nightborn.guild;

public final class CloseQuarters {

  static final double REACH_RISE = 2.0;

  private boolean close;
  private boolean reach;

  public HunterKit.Grip grip(
      final HunterKit kit,
      final boolean boltsLeft,
      final double distance,
      final boolean reachable,
      final boolean finishing) {
    close =
        closes(
            close,
            kit.ranged(),
            boltsLeft,
            reachable,
            distance,
            kit.meleeWithin(),
            kit.rangedBeyond());
    reach = kit.drawsAtReach(reach, distance, reachable);
    if (finishing) {
      return HunterKit.Grip.FINISH;
    }
    if (close) {
      return HunterKit.Grip.CLOSE;
    }
    return reach ? HunterKit.Grip.REACH : HunterKit.Grip.FIGHT;
  }

  public boolean close() {
    return close;
  }

  public static boolean closes(
      final boolean wasClose,
      final boolean shoots,
      final boolean boltsLeft,
      final boolean reachable,
      final double distance,
      final double within,
      final double beyond) {
    if (!shoots) {
      return false;
    }
    if (!boltsLeft) {
      return true;
    }
    if (!reachable) {
      return false;
    }
    if (distance <= within) {
      return true;
    }
    return wasClose && distance <= beyond;
  }

  public static boolean reachable(final double rise, final boolean grounded) {
    return grounded || rise <= REACH_RISE;
  }
}
