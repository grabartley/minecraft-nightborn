package com.grahambartley.nightborn.censer;

public final class SwingPace {

  private SwingPace() {}

  public static boolean counts(final Long lastAt, final long now, final int attackTicks) {
    return lastAt == null || now - lastAt >= attackTicks || now < lastAt;
  }
}
