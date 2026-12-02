package com.grahambartley.nightborn.dismember;

import java.util.Locale;

public enum LimbClip {
  FIT("limb_fit", true),
  TAKE_OFF("limb_take_off", true),
  FITTED("limb_fitted", false),
  FIT_OTHER("limb_fit_other", false),
  REGROWN("regrown", true);

  private final String prefix;
  private final boolean ownHand;

  LimbClip(final String prefix, final boolean ownHand) {
    this.prefix = prefix;
    this.ownHand = ownHand;
  }

  public static LimbClip fitting(final boolean byAnother) {
    return byAnother ? FITTED : FIT;
  }

  public String timing(final BodyPart part) {
    return ownHand ? prefix + "_" + kind(part) : prefix;
  }

  public String clip(final BodyPart part) {
    return ownHand ? timing(part) + "_" + side(part) : prefix;
  }

  private static String kind(final BodyPart part) {
    return LimbKind.of(part).orElseThrow().name().toLowerCase(Locale.ROOT);
  }

  private static String side(final BodyPart part) {
    return part == BodyPart.RIGHT_ARM || part == BodyPart.RIGHT_LEG ? "right" : "left";
  }
}
