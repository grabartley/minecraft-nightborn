package com.grahambartley.nightborn.balance;

import java.util.Optional;

public final class RoundRule {

  public static final int TIME_LIMIT_TICKS = 20 * 180;
  public static final int FALLEN_LIMIT_TICKS = 20 * 10;

  public record Count(int vampiresAlive, int vampiresStanding, int huntersAlive) {}

  public enum Verdict {
    ONGOING,
    VAMPIRES,
    HUNTERS,
    DRAW;

    public boolean over() {
      return this != ONGOING;
    }

    public Optional<Side> winner() {
      return switch (this) {
        case VAMPIRES -> Optional.of(Side.VAMPIRES);
        case HUNTERS -> Optional.of(Side.HUNTERS);
        default -> Optional.empty();
      };
    }
  }

  private RoundRule() {}

  public static int fallenTicks(final int before, final int vampiresStanding) {
    return vampiresStanding > 0 ? 0 : before + 1;
  }

  public static Verdict judge(final Count count, final int fallenTicks, final int ticks) {
    final boolean vampiresLost = count.vampiresAlive() == 0 || fallenTicks >= FALLEN_LIMIT_TICKS;
    final boolean huntersLost = count.huntersAlive() == 0;
    if (vampiresLost && huntersLost) {
      return Verdict.DRAW;
    }
    if (vampiresLost) {
      return Verdict.HUNTERS;
    }
    if (huntersLost) {
      return Verdict.VAMPIRES;
    }
    return ticks >= TIME_LIMIT_TICKS ? Verdict.DRAW : Verdict.ONGOING;
  }
}
