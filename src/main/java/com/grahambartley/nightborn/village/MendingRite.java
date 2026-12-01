package com.grahambartley.nightborn.village;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.UUID;

public record MendingRite(UUID player, UUID cleric, BodyPart part, long endsAt) {

  public static final int TICKS = 60;
  public static final double REACH = 6.0;

  public enum Step {
    PRAY,
    MEND,
    BREAK,
    DROP
  }

  public Step step(
      final boolean playerHere,
      final boolean clericHere,
      final double distance,
      final boolean stillMissing,
      final boolean vampire,
      final long now) {
    if (!playerHere) {
      return Step.DROP;
    }
    if (!clericHere || distance > REACH || !stillMissing || vampire) {
      return Step.BREAK;
    }
    return now >= endsAt ? Step.MEND : Step.PRAY;
  }
}
