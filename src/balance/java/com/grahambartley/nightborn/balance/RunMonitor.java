package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.Nightborn;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

final class RunMonitor {

  record Position(int phase, int phases, int roundsDone, int roundsWanted) {}

  private static final int NAMED = 5;

  private final Watchdog watchdog;
  private final long started;
  private final StallClock stall = new StallClock();
  private long lastReport;
  private int roundsAtLastReport;

  RunMonitor(final Watchdog watchdog, final long now) {
    this.watchdog = watchdog;
    this.started = now;
    this.lastReport = now;
  }

  Optional<String> tick(
      final ServerWorld world,
      final Position position,
      final Supplier<Set<UUID>> stillFighting,
      final long now) {
    final long idle = stall.tick(position.roundsDone());
    if (!Progress.due(now - lastReport)) {
      return Optional.empty();
    }
    final Map<String, Integer> byType = census(world);
    final ShotSweep.Strays strays = ShotSweep.outliving(world, stillFighting.get(), NAMED);
    final double rate = Progress.rate(position.roundsDone() - roundsAtLastReport, now - lastReport);
    Nightborn.LOGGER.info(
        "{}, {} shots outliving their rounds {}, most common {}",
        Progress.line(
            position.phase(),
            position.phases(),
            position.roundsDone(),
            position.roundsWanted(),
            rate,
            Census.total(byType)),
        strays.count(),
        strays.examples(),
        Census.top(byType, NAMED));
    lastReport = now;
    roundsAtLastReport = position.roundsDone();
    final Optional<String> stop =
        watchdog.stop(
            new Watchdog.Reading(
                now - started,
                idle,
                strays.count(),
                position.roundsDone(),
                position.roundsWanted()));
    stop.ifPresent(
        reason ->
            Nightborn.LOGGER.error(
                "[balance] stopped: {}. Most common entities: {}. Shots that outlived their"
                    + " rounds: {}",
                reason,
                Census.top(byType, NAMED),
                strays.examples()));
    return stop;
  }

  private static Map<String, Integer> census(final ServerWorld world) {
    final Map<String, Integer> byType = new TreeMap<>();
    for (final Entity entity : world.iterateEntities()) {
      if (!(entity instanceof PlayerEntity)) {
        byType.merge(EntityType.getId(entity.getType()).toString(), 1, Integer::sum);
      }
    }
    return byType;
  }
}
