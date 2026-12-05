package com.grahambartley.nightborn.gun;

public record Fouling(int cleanShots, int fouledShots, int chokedShots) {

  public enum Stage {
    CLEAN,
    FOULED,
    CHOKED
  }

  static final double CLEAN_BORE_SHARE = 0.2;

  public static Fouling of(
      final int cleanShots, final int fouledShots, final int chokedShots, final int cleanBore) {
    final double stretch = 1.0 + CLEAN_BORE_SHARE * Math.max(0, cleanBore);
    return new Fouling(
        (int) Math.round(cleanShots * stretch),
        (int) Math.round(fouledShots * stretch),
        Math.max(1, chokedShots));
  }

  public Stage stage(final int shots) {
    if (shots <= cleanShots) {
      return Stage.CLEAN;
    }
    return shots <= cleanShots + fouledShots ? Stage.FOULED : Stage.CHOKED;
  }

  public double reloadStretch(final int shots, final int fouledPercent) {
    if (stage(shots) == Stage.CLEAN) {
      return 1.0;
    }
    final double share = Math.min(1.0, (shots - cleanShots) / (double) fouledShots);
    return 1.0 + share * fouledPercent / 100.0;
  }

  public double misfireChance(
      final int nextShot, final int startPercent, final int stepPercent, final boolean misfires) {
    if (!misfires || stage(nextShot) != Stage.CHOKED) {
      return 0.0;
    }
    final int into = Math.min(nextShot - cleanShots - fouledShots, chokedShots) - 1;
    return Math.min(1.0, (startPercent + into * stepPercent) / 100.0);
  }

  public double share(final int shots) {
    return Math.min(1.0, shots / (double) (cleanShots + fouledShots + chokedShots));
  }
}
