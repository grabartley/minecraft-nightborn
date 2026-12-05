package com.grahambartley.nightborn.trick;

public final class TrickClips {

  private TrickClips() {}

  public static String change(
      final String weapon, final TrickForm to, final boolean strike, final boolean rightArm) {
    return weapon
        + (strike ? "_strike" : "")
        + (to == TrickForm.LONG ? "_open_" : "_close_")
        + side(rightArm);
  }

  public static String swing(final String weapon, final TrickForm form, final boolean rightArm) {
    return weapon + (form == TrickForm.LONG ? "_long_sweep_" : "_short_strike_") + side(rightArm);
  }

  static String side(final boolean rightArm) {
    return rightArm ? "right" : "left";
  }
}
