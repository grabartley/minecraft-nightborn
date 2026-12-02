package com.grahambartley.nightborn.dismember;

public record LimbLanding(long landsAt) {

  public enum Step {
    WAIT,
    LAND,
    CUT_SHORT,
    DROP
  }

  public Step step(final boolean here, final boolean broken, final long now) {
    if (!here) {
      return Step.DROP;
    }
    if (broken) {
      return Step.CUT_SHORT;
    }
    return now >= landsAt ? Step.LAND : Step.WAIT;
  }
}
