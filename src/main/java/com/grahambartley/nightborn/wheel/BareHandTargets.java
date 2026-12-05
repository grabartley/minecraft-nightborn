package com.grahambartley.nightborn.wheel;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.Entity;

final class BareHandTargets {

  private final Set<Class<? extends Entity>> declared = ConcurrentHashMap.newKeySet();

  void declare(final Class<? extends Entity> type) {
    declared.add(type);
  }

  boolean serves(final Class<?> type) {
    return declared.stream().anyMatch(known -> known.isAssignableFrom(type));
  }
}
