package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.weakened.Weakened;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

final class RoundWatch {

  private final Measures measures = new Measures();
  private final DownLog downs = new DownLog();
  private final Tally tally = new Tally();
  private final Map<UUID, LeaveReturn> trips = new HashMap<>();
  private final Map<UUID, Float> lastHealth = new HashMap<>();
  private final Map<UUID, Boolean> wasHelpless = new HashMap<>();

  void spawned(final Side side, final LivingEntity fighter) {
    measures.spawned(side, fighter.getMaxHealth());
    lastHealth.put(fighter.getUuid(), fighter.getHealth());
  }

  void sample(
      final Map<Side, List<LivingEntity>> fighters,
      final Function<LivingEntity, Optional<LivingEntity>> targets,
      final int tick) {
    for (final Map.Entry<Side, List<LivingEntity>> team : fighters.entrySet()) {
      final Side side = team.getKey();
      final List<Object> aimedAt = new ArrayList<>();
      for (final LivingEntity fighter : team.getValue()) {
        final boolean alive = fighter.isAlive() && !fighter.isRemoved();
        final boolean helpless = alive && Downed.helpless(fighter);
        if (side == Side.VAMPIRES) {
          downs.sample(fighter.getUuid(), helpless, alive, tick);
        }
        if (!alive) {
          continue;
        }
        heal(side, fighter, helpless);
        if (helpless) {
          continue;
        }
        final Optional<LivingEntity> target = targets.apply(fighter).filter(LivingEntity::isAlive);
        final double distance =
            target.map(foe -> (double) fighter.distanceTo(foe)).orElse(Double.NaN);
        final int weakened = side == Side.VAMPIRES ? Weakened.sources(fighter).level(false) : 0;
        measures.standing(side, distance <= LeaveReturn.NEAR, weakened);
        if (side == Side.VAMPIRES
            && trips.computeIfAbsent(fighter.getUuid(), id -> new LeaveReturn()).update(distance)) {
          measures.returned(side);
        }
        aimedAt.add(target.map(LivingEntity::getUuid).orElse(null));
      }
      if (Focus.counts(team.getValue().size())) {
        measures.focus(side, Focus.attackersPerTarget(aimedAt));
      }
    }
  }

  private void heal(final Side side, final LivingEntity fighter, final boolean helpless) {
    final float now = fighter.getHealth();
    final Float before = lastHealth.put(fighter.getUuid(), now);
    final boolean wasDown = Boolean.TRUE.equals(wasHelpless.put(fighter.getUuid(), helpless));
    if (before != null && !helpless && !wasDown && now > before) {
      measures.healed(side, now - before);
    }
  }

  void hurt(
      final Side victim,
      final Optional<Side> attacker,
      final LivingEntity hurt,
      final DamageSource source,
      final float taken) {
    measures.taken(victim, typeOf(source), taken);
    if (attacker.isPresent() && attacker.get() == victim.other()) {
      tally.hit(attacker.get(), Blows.melee(source), taken);
      measures.dealt(attacker.get(), taken, source.isDirect() && Holds.still(hurt));
    }
  }

  void cast(final Side side, final String power) {
    measures.cast(side, power);
  }

  void staked(final int tick) {
    downs.staked(tick);
  }

  Tally tally() {
    return tally;
  }

  DownLog.Summary downs() {
    return downs.summary();
  }

  Map<Side, SideStats> stats() {
    final Map<Side, SideStats> stats = new EnumMap<>(Side.class);
    for (final Side side : Side.values()) {
      stats.put(side, measures.stats(side));
    }
    return stats;
  }

  static OptionalDouble healthLeft(final List<LivingEntity> winners) {
    return winners.stream()
        .filter(fighter -> fighter.isAlive() && !fighter.isRemoved() && !Downed.helpless(fighter))
        .mapToDouble(fighter -> fighter.getHealth() / fighter.getMaxHealth())
        .average();
  }

  private static String typeOf(final DamageSource source) {
    return source
        .getTypeRegistryEntry()
        .getKey()
        .map(key -> key.getValue().toString())
        .orElse("unknown");
  }
}
