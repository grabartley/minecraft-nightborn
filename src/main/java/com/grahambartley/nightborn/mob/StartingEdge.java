package com.grahambartley.nightborn.mob;

public final class StartingEdge {

  private final EndingEdge idle = new EndingEdge();

  public boolean started(final boolean nowActive) {
    return idle.ended(!nowActive);
  }

  public boolean starting() {
    return idle.ending();
  }

  public void shown(final boolean startingPose, final boolean finished) {
    idle.shown(startingPose, finished);
  }
}
