package com.grahambartley.nightborn.balance;

import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;

public final class Reflex {

  public static final int DEFAULT_SKILL = 70;
  public static final int LATE_TICKS = 10;

  private final int skill;
  private final DoubleSupplier rolls;
  private final Map<String, Integer> late = new HashMap<>();

  public Reflex(final int skill, final DoubleSupplier rolls) {
    this.skill = Math.max(0, Math.min(100, skill));
    this.rolls = rolls;
  }

  public int skill() {
    return skill;
  }

  public boolean act(final String action, final boolean ready) {
    if (!ready) {
      late.remove(action);
      return false;
    }
    final Integer waited = late.get(action);
    if (waited == null) {
      if (rolls.getAsDouble() * 100.0 < skill) {
        return true;
      }
      late.put(action, 1);
      return false;
    }
    if (waited >= LATE_TICKS) {
      late.remove(action);
      return true;
    }
    late.put(action, waited + 1);
    return false;
  }
}
