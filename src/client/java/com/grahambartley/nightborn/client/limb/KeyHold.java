package com.grahambartley.nightborn.client.limb;

public final class KeyHold {

  private final int needed;
  private int held;

  public KeyHold(final int needed) {
    this.needed = needed;
  }

  public boolean tick(final boolean down) {
    held = down ? held + 1 : 0;
    return held == needed;
  }
}
