package com.grahambartley.nightborn.client;

public record HealthBarLayout(int health, int wound, int absorption) {

  public static final int LEFT = 4;
  public static final int INSIDE = 73;
  public static final float MOST_HEARTS_HEALTH = 40.0F;

  public static boolean shows(final boolean vampire, final float maxHealth) {
    return vampire && maxHealth > MOST_HEARTS_HEALTH;
  }

  public static HealthBarLayout of(
      final float health, final float shownHealth, final float maxHealth, final float absorption) {
    final float now = Math.max(0.0F, health);
    final float was = Math.max(now, shownHealth);
    final float extra = Math.max(0.0F, absorption);
    final float capacity = Math.max(1.0F, Math.max(maxHealth, was) + extra);
    final int healthEnd = span(now, capacity);
    final int woundEnd = span(was, capacity);
    return new HealthBarLayout(
        healthEnd, woundEnd - healthEnd, span(was + extra, capacity) - woundEnd);
  }

  public static String label(final float health) {
    return Integer.toString((int) Math.ceil(Math.max(0.0F, health)));
  }

  private static int span(final float amount, final float capacity) {
    return Math.min(INSIDE, Math.round(INSIDE * amount / capacity));
  }
}
