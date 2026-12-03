package com.grahambartley.nightborn.balance;

import java.util.Collection;
import java.util.HashSet;
import java.util.OptionalDouble;
import java.util.Set;

public final class Focus {

  private Focus() {}

  public static OptionalDouble attackersPerTarget(final Collection<?> targets) {
    final Set<Object> distinct = new HashSet<>();
    int attackers = 0;
    for (final Object target : targets) {
      if (target != null) {
        attackers++;
        distinct.add(target);
      }
    }
    return distinct.isEmpty()
        ? OptionalDouble.empty()
        : OptionalDouble.of((double) attackers / distinct.size());
  }

  public static boolean counts(final int teamSize) {
    return teamSize >= 3;
  }
}
