package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.core.Lots;
import java.util.Collection;
import java.util.UUID;

public final class Attendance {

  private Attendance() {}

  public static long turn(final long time, final int attendTicks) {
    return Math.floorDiv(time, attendTicks);
  }

  public static int ticksLeft(final long time, final int attendTicks) {
    return attendTicks - (int) Math.floorMod(time, attendTicks);
  }

  public static boolean stays(
      final boolean headThere, final boolean arrived, final boolean stillApproaching) {
    return headThere && (arrived || stillApproaching);
  }

  public static boolean attends(final UUID member, final Collection<UUID> court, final long turn) {
    return Lots.drawn(court, turn).filter(member::equals).isPresent();
  }
}
