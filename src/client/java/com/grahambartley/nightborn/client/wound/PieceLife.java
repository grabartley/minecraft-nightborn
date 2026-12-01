package com.grahambartley.nightborn.client.wound;

public record PieceLife(float alpha, float scale, boolean crumbling, boolean over) {

  static final int HUMAN_TICKS = 1200;
  static final int FADE_TICKS = 40;
  static final int VAMPIRE_TICKS = 60;
  static final int CRUMBLE_TICKS = 20;

  public static PieceLife at(final int age, final boolean vampire) {
    if (vampire) {
      if (age < VAMPIRE_TICKS) {
        return new PieceLife(1.0F, 1.0F, false, false);
      }
      final float left = 1.0F - (age - VAMPIRE_TICKS) / (float) CRUMBLE_TICKS;
      return left <= 0.0F
          ? new PieceLife(0.0F, 0.0F, false, true)
          : new PieceLife(1.0F, left, true, false);
    }
    if (age >= HUMAN_TICKS) {
      return new PieceLife(0.0F, 1.0F, false, true);
    }
    final int fadeFrom = HUMAN_TICKS - FADE_TICKS;
    return new PieceLife(
        age < fadeFrom ? 1.0F : (HUMAN_TICKS - age) / (float) FADE_TICKS, 1.0F, false, false);
  }
}
