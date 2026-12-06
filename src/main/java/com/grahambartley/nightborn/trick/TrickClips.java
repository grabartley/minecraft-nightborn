package com.grahambartley.nightborn.trick;

import java.util.Locale;

public final class TrickClips {

  public enum Cast {
    WINDUP,
    CAST,
    HAUL;

    String clip() {
      return name().toLowerCase(Locale.ROOT);
    }
  }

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

  public static String cast(final String weapon, final Cast stage, final boolean rightArm) {
    return weapon + "_" + stage.clip() + "_" + side(rightArm);
  }

  public static String brace(final String weapon, final boolean rightArm) {
    return weapon + "_stop_" + side(rightArm);
  }

  static String side(final boolean rightArm) {
    return rightArm ? "right" : "left";
  }
}
