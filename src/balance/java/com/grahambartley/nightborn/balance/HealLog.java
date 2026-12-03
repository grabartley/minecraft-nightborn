package com.grahambartley.nightborn.balance;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HealLog {

  private record Last(float health, boolean helpless) {}

  private final Map<UUID, Last> last = new HashMap<>();

  public float healed(final UUID fighter, final float health, final boolean helpless) {
    final Last before = last.put(fighter, new Last(health, helpless));
    if (before == null || helpless || before.helpless() || health <= before.health()) {
      return 0.0F;
    }
    return health - before.health();
  }
}
