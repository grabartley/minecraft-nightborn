package com.grahambartley.nightborn.client.moment;

import java.util.Arrays;

public final class BatFlap {

  static final int TICKS_PER_FRAME = 2;
  static final int[] BEAT = {0, 1, 2, 1};
  static final int LAST_FRAME = Arrays.stream(BEAT).max().orElse(0);

  private BatFlap() {}

  public static int frame(final int age, final int offset) {
    final int step = Math.floorMod(age + offset, TICKS_PER_FRAME * BEAT.length) / TICKS_PER_FRAME;
    return BEAT[step];
  }
}
