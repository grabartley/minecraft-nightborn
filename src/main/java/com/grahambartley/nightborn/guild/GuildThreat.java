package com.grahambartley.nightborn.guild;

import java.util.List;
import java.util.Optional;

public record GuildThreat(
    boolean player,
    boolean guild,
    boolean leftAlone,
    boolean ownedByAlly,
    boolean targetsAlly,
    int ticksSinceHurtAlly,
    boolean hostile,
    double swornPlayerDistance) {

  public static final int NEVER = Integer.MAX_VALUE;
  public static final double NO_PLAYER = Double.POSITIVE_INFINITY;

  public enum Kind {
    NONE,
    NEAR,
    ATTACKING;

    public boolean any() {
      return this != NONE;
    }
  }

  public record Witness(double distance, boolean spectator, boolean seen) {}

  public static Optional<Kind> early(
      final boolean player,
      final boolean guild,
      final boolean leftAlone,
      final boolean ownedByAlly,
      final boolean targetsAlly) {
    if (player || guild || leftAlone || ownedByAlly) {
      return Optional.of(Kind.NONE);
    }
    return targetsAlly ? Optional.of(Kind.ATTACKING) : Optional.empty();
  }

  public static boolean hostile(
      final boolean monster, final boolean angerable, final boolean angry) {
    return monster && (!angerable || angry);
  }

  public Kind kind(final int memoryTicks, final double nearPlayer) {
    return early(player, guild, leftAlone, ownedByAlly, targetsAlly)
        .orElseGet(
            () -> {
              if (ticksSinceHurtAlly <= memoryTicks) {
                return Kind.ATTACKING;
              }
              return hostile && swornPlayerDistance <= nearPlayer ? Kind.NEAR : Kind.NONE;
            });
  }

  public static int ticksSinceHurt(final int byTarget, final List<Integer> byAllies) {
    return byAllies.stream().reduce(byTarget, Math::min);
  }

  public static double nearestSwornPlayer(final List<Witness> witnesses) {
    return witnesses.stream()
        .filter(witness -> witness.seen() && !witness.spectator())
        .mapToDouble(Witness::distance)
        .min()
        .orElse(NO_PLAYER);
  }

  public static int order(
      final Kind first,
      final double firstDistance,
      final Kind second,
      final double secondDistance) {
    final int byKind = second.compareTo(first);
    return byKind != 0 ? byKind : Double.compare(firstDistance, secondDistance);
  }
}
