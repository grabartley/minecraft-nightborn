package com.grahambartley.nightborn.feeding;

public final class StruggleMeter {

  static final int WINDOW_TICKS = 20;

  private float fill;
  private long windowStart;
  private boolean pressed;
  private int pressesInWindow;

  public float fill() {
    return fill;
  }

  public int percent() {
    return Math.round(fill * 100.0F);
  }

  public boolean press(final long now, final float push, final int mostPerSecond) {
    if (!pressed || now - windowStart >= WINDOW_TICKS) {
      pressed = true;
      windowStart = now;
      pressesInWindow = 0;
    }
    if (pressesInWindow >= mostPerSecond) {
      return false;
    }
    pressesInWindow++;
    fill = Math.min(1.0F, fill + Math.max(0.0F, push));
    return true;
  }

  public void grip(final float perTick) {
    fill *= 1.0F - Math.max(0.0F, Math.min(1.0F, perTick));
  }
}
