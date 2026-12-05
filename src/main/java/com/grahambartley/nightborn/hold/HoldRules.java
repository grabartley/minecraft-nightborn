package com.grahambartley.nightborn.hold;

import java.util.Optional;

public final class HoldRules {

  private HoldRules() {}

  public static boolean takes(
      final HoldState state, final long now, final boolean boss, final boolean alive) {
    return alive && !boss && !state.held(now) && now >= state.immuneUntil();
  }

  public static HoldState start(
      final HoldKind kind, final long now, final int ticks, final int immuneTicks) {
    return start(kind, now, ticks, immuneTicks, false);
  }

  public static HoldState start(
      final HoldKind kind,
      final long now,
      final int ticks,
      final int immuneTicks,
      final boolean opening) {
    final long until = now + Math.max(1, ticks);
    return new HoldState(
        Optional.of(kind),
        until,
        until + Math.max(0, immuneTicks),
        opening && kind == HoldKind.STAGGER);
  }

  public static int length(final HoldKind kind, final int ticks, final int markBonus) {
    return kind == HoldKind.STAGGER ? ticks + Math.max(0, markBonus) : ticks;
  }

  public static boolean stopsAttacks(final Optional<HoldKind> kind, final boolean bitten) {
    return bitten || kind.map(HoldKind::stopsAttacks).orElse(false);
  }

  public static boolean stopsPower(
      final Optional<HoldKind> kind, final boolean bitten, final boolean moves) {
    return bitten || kind.map(held -> held.stopsPower(moves)).orElse(false);
  }

  public static boolean ended(final HoldState state, final long now) {
    return state.kind().isPresent() && now >= state.until();
  }
}
