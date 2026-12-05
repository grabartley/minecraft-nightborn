package com.grahambartley.nightborn.trick;

import java.util.UUID;

public record BleedRun(UUID victim, int blows, long firstAt) {

  public BleedRun next(final UUID struck, final long now, final int windowTicks) {
    return struck.equals(victim) && now - firstAt <= windowTicks
        ? new BleedRun(victim, blows + 1, firstAt)
        : new BleedRun(struck, 1, now);
  }

  public static BleedRun first(final UUID struck, final long now) {
    return new BleedRun(struck, 1, now);
  }

  public boolean opens(final boolean windowBlow, final int afterBlows) {
    return windowBlow || blows >= afterBlows;
  }
}
