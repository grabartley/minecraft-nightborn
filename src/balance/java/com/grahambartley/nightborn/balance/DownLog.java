package com.grahambartley.nightborn.balance;

import java.util.HashSet;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.UUID;

public final class DownLog {

  public record Summary(int downed, int staked, int rose, OptionalDouble secondsToStake) {

    public static final Summary NONE = new Summary(0, 0, 0, OptionalDouble.empty());
  }

  private final Set<UUID> down = new HashSet<>();
  private int downed;
  private int staked;
  private int rose;
  private int firstDown = -1;
  private int firstStake = -1;

  public void sample(
      final UUID vampire, final boolean helpless, final boolean alive, final int tick) {
    if (helpless && alive && down.add(vampire)) {
      downed++;
      if (firstDown < 0) {
        firstDown = tick;
      }
    } else if (!helpless && down.remove(vampire) && alive) {
      rose++;
    } else if (!alive) {
      down.remove(vampire);
    }
  }

  public void staked(final int tick) {
    staked++;
    if (firstStake < 0) {
      firstStake = tick;
    }
  }

  public Summary summary() {
    final OptionalDouble seconds =
        firstDown >= 0 && firstStake >= firstDown
            ? OptionalDouble.of((firstStake - firstDown) / 20.0)
            : OptionalDouble.empty();
    return new Summary(downed, staked, rose, seconds);
  }
}
