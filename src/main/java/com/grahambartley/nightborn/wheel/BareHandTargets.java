package com.grahambartley.nightborn.wheel;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class BareHandTargets {

  private final Set<Class<?>> declared = ConcurrentHashMap.newKeySet();

  public void declare(final Class<?> type) {
    declared.add(type);
  }

  public boolean serves(final Class<?> type) {
    return declared.stream().anyMatch(known -> known.isAssignableFrom(type));
  }

  public Set<Class<?>> declared() {
    return Set.copyOf(declared);
  }
}
