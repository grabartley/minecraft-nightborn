package com.grahambartley.nightborn.village;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.UUID;

public record MendingRite(UUID player, UUID cleric, BodyPart part, long endsAt) {

  public static final int TICKS = 60;
  public static final String KNEEL = "rite_kneel";
  public static final String RISE = "rite_rise";
  public static final double REACH = 6.0;

  public enum Offer {
    PASS,
    REFUSE,
    BUSY,
    SILVER_FIRST,
    BEGIN
  }

  public enum Step {
    PRAY,
    MEND,
    BREAK,
    NO_APPLE,
    DROP
  }

  public static Offer offer(
      final boolean adultCleric,
      final boolean holdsApple,
      final boolean vampire,
      final boolean busy,
      final boolean mendable,
      final boolean silverFitted) {
    if (!adultCleric || !holdsApple) {
      return Offer.PASS;
    }
    if (vampire) {
      return Offer.REFUSE;
    }
    if (busy) {
      return Offer.BUSY;
    }
    if (mendable) {
      return Offer.BEGIN;
    }
    return silverFitted ? Offer.SILVER_FIRST : Offer.PASS;
  }

  public Step step(
      final boolean playerHere,
      final boolean clericHere,
      final double distance,
      final boolean stillMissing,
      final boolean vampire,
      final boolean hasApple,
      final long now) {
    if (!playerHere) {
      return Step.DROP;
    }
    if (!clericHere || distance > REACH || !stillMissing || vampire) {
      return Step.BREAK;
    }
    if (now < endsAt) {
      return Step.PRAY;
    }
    return hasApple ? Step.MEND : Step.NO_APPLE;
  }
}
