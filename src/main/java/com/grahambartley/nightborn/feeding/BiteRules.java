package com.grahambartley.nightborn.feeding;

public final class BiteRules {

  public static final int PER_THOUSAND = 1000;
  static final int PERCENT = 100;

  private BiteRules() {}

  public enum Decision {
    BITE,
    FINISH,
    NOT_A_VAMPIRE,
    NOT_A_BITE,
    HELPLESS,
    HEADLESS,
    GUARDED,
    NO_WARM_BLOOD,
    WARDED,
    STEADFAST,
    PVP_OFF;

    public boolean bites() {
      return this == BITE;
    }

    public boolean finishes() {
      return this == FINISH;
    }

    public boolean claimsTheInteraction() {
      return this == BITE
          || this == FINISH
          || this == PVP_OFF
          || this == HELPLESS
          || this == HEADLESS
          || this == GUARDED
          || this == WARDED
          || this == STEADFAST;
    }
  }

  public record Biter(
      boolean vampire, boolean sneaking, boolean emptyHand, boolean downed, boolean headless) {}

  public record Target(
      boolean warmBlood,
      boolean vampire,
      boolean player,
      boolean alive,
      boolean warded,
      boolean finishable,
      boolean guarded,
      boolean pinned,
      boolean steadfast) {}

  public static boolean drinkable(final boolean warmBlood, final boolean vampire) {
    return warmBlood && !vampire;
  }

  public static boolean finishable(
      final float health, final float maxHealth, final int thresholdPercent) {
    return maxHealth > 0.0F && health > 0.0F && health < maxHealth * thresholdPercent / PERCENT;
  }

  public enum Turning {
    FEEDS,
    TOO_LITTLE_BLOOD,
    MAY_TURN
  }

  public static Turning turning(
      final boolean turningBite,
      final boolean humanVictim,
      final boolean playersCanTurnPlayers,
      final int blood,
      final int cost) {
    if (!turningBite || !humanVictim || !playersCanTurnPlayers) {
      return Turning.FEEDS;
    }
    return blood < cost ? Turning.TOO_LITTLE_BLOOD : Turning.MAY_TURN;
  }

  public static boolean startsSickness(
      final boolean victimIsHumanPlayer, final int roll, final int chancePerThousand) {
    return victimIsHumanPlayer && roll < chancePerThousand;
  }

  public static int perThousand(final int percent) {
    return percent * PER_THOUSAND / PERCENT;
  }

  public static int turningCost(final int fullBar, final int percent) {
    return (int) Math.ceil(Math.max(0, fullBar) * Math.max(0, percent) / (double) PERCENT);
  }

  public static Decision decide(final Biter biter, final Target target, final boolean pvp) {
    if (!biter.vampire()) {
      return Decision.NOT_A_VAMPIRE;
    }
    if (!biter.emptyHand() || !biter.sneaking() && !target.finishable() && !target.pinned()) {
      return Decision.NOT_A_BITE;
    }
    if (!target.alive() || !drinkable(target.warmBlood(), target.vampire())) {
      return Decision.NO_WARM_BLOOD;
    }
    if (biter.downed()) {
      return Decision.HELPLESS;
    }
    if (biter.headless()) {
      return Decision.HEADLESS;
    }
    if (target.guarded()) {
      return Decision.GUARDED;
    }
    if (target.warded()) {
      return Decision.WARDED;
    }
    if (target.steadfast()) {
      return Decision.STEADFAST;
    }
    if (target.player() && !pvp) {
      return Decision.PVP_OFF;
    }
    return biter.sneaking() || !target.finishable() ? Decision.BITE : Decision.FINISH;
  }
}
