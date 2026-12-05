package com.grahambartley.nightborn.balance;

public record WinRange(double low, double high) {

  static final double Z = 1.96;

  public static WinRange of(final double share, final int rounds) {
    if (rounds <= 0) {
      return new WinRange(0.0, 1.0);
    }
    final double zz = Z * Z / rounds;
    final double centre = (share + zz / 2.0) / (1.0 + zz);
    final double half =
        Z * Math.sqrt(share * (1.0 - share) / rounds + zz / (4.0 * rounds)) / (1.0 + zz);
    return new WinRange(Math.max(0.0, centre - half), Math.min(1.0, centre + half));
  }

  public boolean settles(final Band band) {
    return band.contains(low) == band.contains(high) && (band.contains(low) || !straddles(band));
  }

  private boolean straddles(final Band band) {
    return low < band.low() && high > band.high();
  }
}
