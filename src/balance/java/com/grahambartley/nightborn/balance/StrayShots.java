package com.grahambartley.nightborn.balance;

import java.util.Set;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

final class StrayShots {

  private StrayShots() {}

  static boolean fromRound(@Nullable final UUID owner, final Set<UUID> roundFighters) {
    return owner != null && roundFighters.contains(owner);
  }
}
