package com.grahambartley.nightborn.mob.court;

public final class Escort {

  private Escort() {}

  public static boolean released(final boolean leaderAlive, final boolean leaderOut) {
    return !leaderAlive || !leaderOut;
  }

  public static boolean closesUp(final double distanceSquared, final double within) {
    return distanceSquared > within * within;
  }
}
