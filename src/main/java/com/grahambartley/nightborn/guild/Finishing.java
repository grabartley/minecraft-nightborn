package com.grahambartley.nightborn.guild;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

public final class Finishing {

  private final Set<UUID> declined = new HashSet<>();
  @Nullable private UUID vampire;
  private int hits;
  private int lastAttacked;

  public boolean on(final UUID id) {
    return id.equals(vampire);
  }

  public void begin(final UUID id, final int lastAttackedTime) {
    vampire = id;
    hits = 0;
    lastAttacked = lastAttackedTime;
  }

  public void tick(final int lastAttackedTime) {
    if (vampire != null && lastAttackedTime != lastAttacked) {
      lastAttacked = lastAttackedTime;
      hits++;
    }
  }

  public boolean givesUp(final int giveUpHits) {
    return giveUpHits > 0 && hits >= giveUpHits;
  }

  public void end(final int giveUpHits) {
    if (vampire != null && givesUp(giveUpHits)) {
      declined.add(vampire);
    }
    vampire = null;
    hits = 0;
  }

  public boolean declines(final UUID id) {
    return declined.contains(id);
  }

  public void forget(final Predicate<UUID> stillDown) {
    declined.removeIf(id -> !stillDown.test(id));
  }
}
