package com.grahambartley.nightborn.balance;

import java.util.Locale;

public enum Scene {
  OPEN(18000, 0),
  PREPARED(18000, 20 * 30),
  HOUSE(18000, 0),
  SUNLIGHT(6000, 0);

  private final int timeOfDay;
  private final int vampireDelayTicks;

  Scene(final int timeOfDay, final int vampireDelayTicks) {
    this.timeOfDay = timeOfDay;
    this.vampireDelayTicks = vampireDelayTicks;
  }

  public int timeOfDay() {
    return timeOfDay;
  }

  public int vampireDelayTicks() {
    return vampireDelayTicks;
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
