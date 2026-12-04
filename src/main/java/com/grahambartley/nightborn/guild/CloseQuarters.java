package com.grahambartley.nightborn.guild;

public final class CloseQuarters {

  private boolean close;

  public HunterKit.Grip grip(
      final HunterKit kit,
      final boolean boltsLeft,
      final double distance,
      final boolean finishing) {
    close =
        closes(
            close,
            kit.bolt().isPresent(),
            boltsLeft,
            distance,
            kit.meleeWithin(),
            kit.rangedBeyond());
    if (finishing) {
      return HunterKit.Grip.FINISH;
    }
    return close ? HunterKit.Grip.CLOSE : HunterKit.Grip.FIGHT;
  }

  public boolean close() {
    return close;
  }

  public static boolean closes(
      final boolean wasClose,
      final boolean shoots,
      final boolean boltsLeft,
      final double distance,
      final double within,
      final double beyond) {
    if (!shoots) {
      return false;
    }
    if (!boltsLeft || distance <= within) {
      return true;
    }
    return wasClose && distance <= beyond;
  }
}
