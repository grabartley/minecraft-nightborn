package com.grahambartley.nightborn.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class HeldSince {

  private HeldSince() {}

  public static Map<Integer, Long> next(
      final Map<Integer, Long> before, final Set<Integer> heldNow, final long now) {
    final Map<Integer, Long> after = new HashMap<>();
    heldNow.forEach(victim -> after.put(victim, before.getOrDefault(victim, now)));
    return after;
  }
}
