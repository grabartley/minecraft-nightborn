package com.grahambartley.nightborn.mob.brain;

public record TrickReach(
    boolean carried,
    boolean longForm,
    double shortReach,
    double longReach,
    double targetDistance,
    boolean braces) {

  public static final TrickReach NONE = new TrickReach(false, false, 0.0, 0.0, Double.NaN, false);

  public TrickReach(
      final boolean carried,
      final boolean longForm,
      final double shortReach,
      final double longReach,
      final double targetDistance) {
    this(carried, longForm, shortReach, longReach, targetDistance, false);
  }

  double bracesFlag() {
    return carried ? flag(braces) : Double.NaN;
  }

  double longFormFlag() {
    return carried ? flag(longForm) : Double.NaN;
  }

  double pastShortReach() {
    return carried && !Double.isNaN(targetDistance)
        ? flag(targetDistance >= shortReach)
        : Double.NaN;
  }

  double inLongReach() {
    return carried && !Double.isNaN(targetDistance) ? flag(targetDistance < longReach) : Double.NaN;
  }

  private static double flag(final boolean on) {
    return on ? 1.0 : 0.0;
  }
}
