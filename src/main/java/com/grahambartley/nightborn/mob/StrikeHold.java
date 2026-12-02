package com.grahambartley.nightborn.mob;

public final class StrikeHold {

  private final int length;
  private int left;

  public StrikeHold(final int length) {
    this.length = length;
  }

  public void tick(final boolean swinging, final int swingTicks) {
    if (swinging && swingTicks == 0) {
      left = length;
    } else if (left > 0) {
      left--;
    }
  }

  public boolean striking() {
    return left > 0;
  }
}
