package com.grahambartley.nightborn.moment;

import java.util.List;

public final class MomentSchedule {

  private MomentSchedule() {}

  public static List<MomentBeat> due(
      final List<MomentBeat> beats, final int tick, final int cameraTicks) {
    return beats.stream().filter(beat -> beat.tick(cameraTicks) == tick).toList();
  }

  public static List<MomentBeat> before(
      final List<MomentBeat> beats, final int tick, final int cameraTicks) {
    return beats.stream().filter(beat -> beat.tick(cameraTicks) < tick).toList();
  }
}
