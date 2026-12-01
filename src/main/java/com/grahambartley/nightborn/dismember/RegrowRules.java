package com.grahambartley.nightborn.dismember;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

public final class RegrowRules {

  static final int PULSE_TICKS = 20;
  static final int TICKS_PER_MINUTE = 1200;

  private RegrowRules() {}

  public record Outcome(BodyState body, Set<BodyPart> regrown) {

    public Outcome {
      regrown = Set.copyOf(regrown);
    }

    public boolean changed(final BodyState before) {
      return !body.equals(before);
    }
  }

  public static boolean pulses(final int age) {
    return age % PULSE_TICKS == 0;
  }

  public static int fullTicks(final int minutes) {
    return Math.max(1, minutes * TICKS_PER_MINUTE);
  }

  public static int advance(final boolean mends, final double healingSpeed) {
    return mends ? (int) Math.round(PULSE_TICKS * (1.0 + Math.max(0.0, healingSpeed))) : 0;
  }

  public static int secondsLeft(final Regrow regrow, final double healingSpeed) {
    final int perPulse = advance(true, healingSpeed);
    return (regrow.left() + perPulse - 1) / perPulse;
  }

  public static Outcome tick(
      final BodyState body, final long now, final int fullTicks, final int advance) {
    return each(
        body,
        lost -> {
          if (lost.regrow().isPresent()) {
            return lost.regrowing(lost.regrow().get().advanced(advance));
          }
          return lost.bleeding(now) ? lost : lost.regrowing(Regrow.start(fullTicks));
        });
  }

  public static Outcome shorten(final BodyState body, final double share) {
    return each(
        body,
        lost -> lost.regrow().map(regrow -> lost.regrowing(regrow.shortened(share))).orElse(lost));
  }

  public static Outcome regrowAll(final BodyState body) {
    return each(body, lost -> lost.regrowing(new Regrow(0, 1)));
  }

  private static Outcome each(final BodyState body, final UnaryOperator<LostPart> step) {
    final Map<BodyPart, LostPart> next = new EnumMap<>(BodyPart.class);
    final Set<BodyPart> regrown = EnumSet.noneOf(BodyPart.class);
    body.parts()
        .forEach(
            (part, lost) -> {
              if (lost.condition() != LimbCondition.MISSING) {
                next.put(part, lost);
                return;
              }
              final LostPart stepped = step.apply(lost);
              if (stepped.regrow().filter(Regrow::done).isPresent()) {
                regrown.add(part);
              } else {
                next.put(part, stepped);
              }
            });
    return new Outcome(
        regrown.isEmpty() && next.equals(body.parts())
            ? body
            : new BodyState(next, body.lastCutAt()),
        regrown);
  }
}
