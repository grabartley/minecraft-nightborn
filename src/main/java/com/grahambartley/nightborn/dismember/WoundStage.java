package com.grahambartley.nightborn.dismember;

public enum WoundStage {
  FRESH,
  CLOSED,
  REGROWING;

  public static WoundStage of(final LostPart lost, final long now, final boolean vampire) {
    if (lost.regrowTicks().isPresent()) {
      return REGROWING;
    }
    if (vampire || lost.bleeding(now)) {
      return FRESH;
    }
    return CLOSED;
  }
}
