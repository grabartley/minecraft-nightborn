package com.grahambartley.nightborn.balance;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

public final class Measures {

  private static final class Running {
    private int fighters;
    private double spawnHealth;
    private double healed;
    private double taken;
    private long standingTicks;
    private long reachTicks;
    private long weakenedTicks;
    private long powersStoppedTicks;
    private int returns;
    private double focusSum;
    private int focusSamples;
    private double dealt;
    private double windowDamage;
    private int casts;
    private final Map<String, Integer> powers = new TreeMap<>();
    private final Map<String, Double> takenByType = new TreeMap<>();

    private SideStats stats() {
      return new SideStats(
          fighters,
          spawnHealth,
          healed,
          taken,
          standingTicks,
          reachTicks,
          weakenedTicks,
          powersStoppedTicks,
          returns,
          focusSum,
          focusSamples,
          dealt,
          windowDamage,
          casts,
          powers,
          takenByType);
    }
  }

  private final Map<Side, Running> sides = new EnumMap<>(Side.class);
  private final Set<UUID> arrived = new HashSet<>();

  private Running of(final Side side) {
    return sides.computeIfAbsent(side, key -> new Running());
  }

  public boolean arrived(
      final Side side, final UUID fighter, final int age, final float maxHealth) {
    if (age < 1) {
      return false;
    }
    if (arrived.add(fighter)) {
      final Running running = of(side);
      running.fighters++;
      running.spawnHealth += maxHealth;
    }
    return true;
  }

  public void healed(final Side side, final float amount) {
    if (amount > 0.0F) {
      of(side).healed += amount;
    }
  }

  public void taken(final Side side, final String damageType, final float amount) {
    if (amount > 0.0F) {
      final Running running = of(side);
      running.taken += amount;
      running.takenByType.merge(damageType, (double) amount, Double::sum);
    }
  }

  public void dealt(final Side attacker, final float amount, final boolean directBlowOnHeld) {
    if (amount <= 0.0F) {
      return;
    }
    final Running running = of(attacker);
    running.dealt += amount;
    if (directBlowOnHeld) {
      running.windowDamage += amount;
    }
  }

  public void standing(
      final Side side, final boolean inReach, final int weakened, final boolean powersStopped) {
    final Running running = of(side);
    running.standingTicks++;
    if (inReach) {
      running.reachTicks++;
    }
    if (weakened > 0) {
      running.weakenedTicks++;
    }
    if (powersStopped) {
      running.powersStoppedTicks++;
    }
  }

  public void focus(final Side side, final OptionalDouble attackersPerTarget) {
    if (attackersPerTarget.isPresent()) {
      final Running running = of(side);
      running.focusSum += attackersPerTarget.getAsDouble();
      running.focusSamples++;
    }
  }

  public void returned(final Side side) {
    of(side).returns++;
  }

  public void cast(final Side side, final String power) {
    final Running running = of(side);
    running.casts++;
    running.powers.merge(power, 1, Integer::sum);
  }

  public void used(final Side side, final String gear) {
    of(side).powers.merge(gear, 1, Integer::sum);
  }

  public SideStats stats(final Side side) {
    final Running running = sides.get(side);
    return running == null ? SideStats.NONE : running.stats();
  }
}
