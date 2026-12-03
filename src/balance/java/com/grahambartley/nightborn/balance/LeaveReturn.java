package com.grahambartley.nightborn.balance;

public final class LeaveReturn {

  public static final double NEAR = 3.0;
  public static final double FAR = 8.0;

  private enum State {
    APART,
    NEAR,
    LEFT
  }

  private State state = State.APART;
  private int returns;

  public boolean update(final double distance) {
    if (Double.isNaN(distance)) {
      return false;
    }
    if (distance <= NEAR) {
      final boolean back = state == State.LEFT;
      state = State.NEAR;
      if (back) {
        returns++;
      }
      return back;
    }
    if (distance > FAR && state == State.NEAR) {
      state = State.LEFT;
    }
    return false;
  }

  public int returns() {
    return returns;
  }
}
