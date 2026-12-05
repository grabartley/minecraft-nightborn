package com.grahambartley.nightborn.client.anim;

public final class SwingStart {

  private boolean swinging;
  private int swingTicks;

  public boolean started(final boolean nowSwinging, final int nowTicks) {
    final boolean started = nowSwinging && (!swinging || nowTicks < swingTicks);
    swinging = nowSwinging;
    swingTicks = nowTicks;
    return started;
  }
}
