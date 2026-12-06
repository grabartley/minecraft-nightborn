package com.grahambartley.nightborn.guild;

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

  public Kind kind(final int memoryTicks, final double nearPlayer) {
    if (player || guild || leftAlone || ownedByAlly) {
      return Kind.NONE;
    }
    if (targetsAlly || ticksSinceHurtAlly <= memoryTicks) {
      return Kind.ATTACKING;
    }
    return hostile && swornPlayerDistance <= nearPlayer ? Kind.NEAR : Kind.NONE;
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
