package com.grahambartley.nightborn.dismember;

public enum WoundStage {
  FRESH,
  CLOSED,
  BONE,
  FLESH;

  public static WoundStage of(
      final LostPart lost, final long now, final boolean vampire, final RegrowStages stages) {
    if (vampire && lost.regrow().isPresent()) {
      return stages.stage(lost.regrow().get());
    }
    if (vampire || lost.bleeding(now)) {
      return FRESH;
    }
    return CLOSED;
  }
}
