package com.grahambartley.nightborn.balance;

final class StallClock {

  private int lastDone;
  private long idleTicks;

  long tick(final int roundsDone) {
    idleTicks = roundsDone == lastDone ? idleTicks + 1 : 0;
    lastDone = roundsDone;
    return idleTicks;
  }
}
