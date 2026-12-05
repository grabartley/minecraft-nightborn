package com.grahambartley.nightborn.client.anim;

import java.util.Optional;

public final class HandCrossbowCue {

  public enum Act {
    NONE,
    START,
    STOP
  }

  static final String RELOAD_PREFIX = "hand_crossbow_reload_";

  private HandCrossbowCue() {}

  public static Act decide(final Optional<String> wanted, final String playing) {
    if (wanted.isPresent()) {
      return wanted.get().equals(playing) ? Act.NONE : Act.START;
    }
    return owns(playing) ? Act.STOP : Act.NONE;
  }

  public static boolean owns(final String clip) {
    return clip.startsWith(RELOAD_PREFIX);
  }
}
