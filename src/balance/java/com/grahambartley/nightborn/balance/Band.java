package com.grahambartley.nightborn.balance;

import java.util.Locale;

public record Band(double low, double high, boolean underHigh, Unit unit) {

  public enum Unit {
    SHARE,
    SECONDS,
    COUNT,
    TIMES
  }

  public static Band between(final double low, final double high, final Unit unit) {
    return new Band(low, high, false, unit);
  }

  public static Band under(final double high, final Unit unit) {
    return new Band(Double.NEGATIVE_INFINITY, high, true, unit);
  }

  public static Band atLeast(final double low, final Unit unit) {
    return new Band(low, Double.POSITIVE_INFINITY, false, unit);
  }

  public boolean contains(final double value) {
    final boolean belowTop = underHigh ? value < high : value <= high;
    return value >= low && belowTop;
  }

  public String format(final double value) {
    return switch (unit) {
      case SHARE -> String.format(Locale.ROOT, "%.0f%%", value * 100.0);
      case SECONDS -> String.format(Locale.ROOT, "%.1f s", value);
      case COUNT -> String.format(Locale.ROOT, "%.1f", value);
      case TIMES -> String.format(Locale.ROOT, "%.2fx", value);
    };
  }

  public String text() {
    if (underHigh) {
      return "under " + format(high);
    }
    if (high == Double.POSITIVE_INFINITY) {
      return format(low) + " or more";
    }
    return format(low) + " to " + format(high);
  }
}
