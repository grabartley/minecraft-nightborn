package com.grahambartley.nightborn.house;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AnswerGap {

  public static final int TICKS = 60;

  private final Map<UUID, Long> lastSpoke = new HashMap<>();

  public boolean speaks(final UUID speaker, final long now) {
    lastSpoke.values().removeIf(at -> !quiet(at, now));
    if (lastSpoke.containsKey(speaker)) {
      return false;
    }
    lastSpoke.put(speaker, now);
    return true;
  }

  public void forget() {
    lastSpoke.clear();
  }

  int remembered() {
    return lastSpoke.size();
  }

  private static boolean quiet(final long at, final long now) {
    return now >= at && now - at < TICKS;
  }
}
