package com.grahambartley.nightborn.balance;

import java.util.Locale;

public enum Scene {
  OPEN(18000, 0, false),
  PREPARED(18000, 20 * 30, false),
  HOUSE(18000, 0, true),
  SUNLIGHT(6000, 0, false);

  private final int timeOfDay;
  private final int vampireDelayTicks;
  private final boolean vampiresAtHome;

  Scene(final int timeOfDay, final int vampireDelayTicks, final boolean vampiresAtHome) {
    this.timeOfDay = timeOfDay;
    this.vampireDelayTicks = vampireDelayTicks;
    this.vampiresAtHome = vampiresAtHome;
  }

  public int timeOfDay() {
    return timeOfDay;
  }

  public int vampireDelayTicks() {
    return vampireDelayTicks;
  }

  public boolean vampiresAtHome() {
    return vampiresAtHome;
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }

  public String title() {
    return switch (this) {
      case OPEN -> "Open ground at night";
      case PREPARED -> "Prepared ground";
      case HOUSE -> "A vampire's house";
      case SUNLIGHT -> "Sunlight in reach";
    };
  }
}
