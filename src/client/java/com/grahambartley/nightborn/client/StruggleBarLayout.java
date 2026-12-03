package com.grahambartley.nightborn.client;

public record StruggleBarLayout(int x, int y, int fill, int textY) {

  static final int WIDTH = 182;
  static final int HEIGHT = 5;
  static final int ABOVE_BOTTOM = 72;
  static final int TEXT_GAP = 10;

  public static StruggleBarLayout of(
      final int screenWidth, final int screenHeight, final float share) {
    final int x = (screenWidth - WIDTH) / 2;
    final int y = screenHeight - ABOVE_BOTTOM;
    final float clamped = Math.max(0.0F, Math.min(1.0F, share));
    return new StruggleBarLayout(x, y, Math.round(clamped * WIDTH), y - TEXT_GAP);
  }
}
