package com.grahambartley.nightborn.gun;

import java.util.ArrayList;
import java.util.List;

public final class Reload {

  public enum Step {
    POWDER,
    PRIME,
    SEAT,
    RAM
  }

  static final int TICKS_A_SECOND = 20;

  private Reload() {}

  public static List<Step> left(final GunState state) {
    final List<Step> steps = new ArrayList<>();
    if (state.loaded()) {
      return steps;
    }
    if (state.takesPowder()) {
      steps.add(Step.POWDER);
    }
    for (int done = state.steps(); done < GunState.STEPS; done++) {
      steps.add(Step.values()[done + 1]);
    }
    return steps;
  }

  public static boolean ready(
      final GunState state, final boolean gunpowder, final boolean round) {
    if (state.loaded()) {
      return false;
    }
    return (!state.takesPowder() || gunpowder) && (state.steps() >= GunState.SEATED || round);
  }

  public static String cue(final Step step) {
    return switch (step) {
      case POWDER, PRIME -> GunCues.PRIME;
      case SEAT -> GunCues.SEAT;
      case RAM -> GunCues.RAM;
    };
  }

  public static int stepTicks(final float chargeSeconds, final double stretch) {
    final double total = Math.max(0.0, chargeSeconds) * TICKS_A_SECOND * Math.max(1.0, stretch);
    return Math.max(1, (int) Math.round(total / GunState.STEPS));
  }

  public static float seconds(final int ticks) {
    return ticks / (float) TICKS_A_SECOND;
  }

  public static boolean stepEnds(final int usedTicks, final int stepTicks) {
    return usedTicks > 0 && usedTicks % stepTicks == 0;
  }

  public static boolean pausedBy(final boolean reloading, final boolean attacksWithOtherHand) {
    return reloading && attacksWithOtherHand;
  }
}
