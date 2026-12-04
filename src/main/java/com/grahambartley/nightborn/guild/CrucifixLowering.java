package com.grahambartley.nightborn.guild;

final class CrucifixLowering {

  private int ticksLeft;

  HunterAction tick(final boolean raised, final boolean lowered) {
    if (raised) {
      ticksLeft = 0;
      return HunterAction.RAISE_CRUCIFIX;
    }
    if (lowered) {
      ticksLeft = HunterAction.LOWER_TICKS;
    }
    if (ticksLeft > 0) {
      ticksLeft--;
      return HunterAction.LOWER_CRUCIFIX;
    }
    return HunterAction.NONE;
  }

  void stop() {
    ticksLeft = 0;
  }
}
