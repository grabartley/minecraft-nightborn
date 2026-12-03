package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.batform.BatEffort;
import com.grahambartley.nightborn.config.CoreSettings;
import net.minecraft.world.Difficulty;

public final class BloodMetabolism {

  static final float EXHAUSTION_PER_BLOOD = 4.0F;
  static final float MAX_EXHAUSTION = 40.0F;
  static final double MIN_RATE = 0.01;

  private BloodMetabolism() {}

  public record State(
      int blood,
      float exhaustion,
      float health,
      float maxHealth,
      Difficulty difficulty,
      boolean mayHeal,
      int flightDrainSeconds,
      int age,
      double healingSpeed,
      boolean asleep) {}

  public record Outcome(int blood, float exhaustion, boolean mends, boolean heals) {}

  public static final int GROUNDED = 0;

  public static Outcome tick(
      final State state, final int restingDrainSeconds, final HealPace.Paces paces) {
    final boolean peaceful = state.difficulty() == Difficulty.PEACEFUL;
    float exhaustion = state.exhaustion();
    if (!peaceful && !state.asleep()) {
      exhaustion += drainPerTick(restingDrainSeconds);
      if (state.flightDrainSeconds() > GROUNDED) {
        exhaustion += drainPerTick(state.flightDrainSeconds());
      }
    }
    int blood = state.blood();
    if (exhaustion >= EXHAUSTION_PER_BLOOD) {
      exhaustion -= EXHAUSTION_PER_BLOOD;
      if (!peaceful) {
        blood = Math.max(0, blood - 1);
      }
    }
    final HealPace pace = pace(state.mayHeal(), blood, paces);
    final boolean mends = pace.mends();
    final boolean heals =
        mends
            && state.age() % pace.ticks(paces, state.healingSpeed()) == 0
            && state.health() < state.maxHealth();
    return new Outcome(blood, Math.min(exhaustion, MAX_EXHAUSTION), mends, heals);
  }

  public static boolean mayHeal(
      final boolean naturalRegeneration,
      final boolean downed,
      final boolean bleeding,
      final boolean sunBurning,
      final boolean held,
      final boolean recentlyHurt) {
    return naturalRegeneration && !downed && !bleeding && !sunBurning && !held && !recentlyHurt;
  }

  public static HealPace pace(final boolean mayHeal, final int blood, final HealPace.Paces paces) {
    return mayHeal ? HealPace.of(blood, paces) : HealPace.NONE;
  }

  public static int flightDrainSeconds(
      final BatEffort bat, final boolean levitating, final CoreSettings settings) {
    return switch (bat) {
      case SPRINTING -> settings.batSprintDrainSeconds();
      case FLYING -> settings.batDrainSeconds();
      case RESTING -> GROUNDED;
      case NONE -> levitating ? settings.levitationDrainSeconds() : GROUNDED;
    };
  }

  public static double flightRate(
      final BatEffort bat,
      final boolean levitating,
      final double drainRate,
      final double levitationShare) {
    return bat == BatEffort.NONE && levitating ? drainRate * levitationShare : drainRate;
  }

  public static int atRate(final int secondsPerBlood, final double drainRate) {
    if (secondsPerBlood <= GROUNDED) {
      return secondsPerBlood;
    }
    return Math.max(1, (int) Math.round(secondsPerBlood / Math.max(MIN_RATE, drainRate)));
  }

  private static float drainPerTick(final int secondsPerBlood) {
    return EXHAUSTION_PER_BLOOD / (secondsPerBlood * 20.0F);
  }
}
