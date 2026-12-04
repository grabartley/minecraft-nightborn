package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.Nightborn;
import java.util.ArrayList;
import java.util.List;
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

  private static final int NAMED = 5;

  private final Watchdog watchdog;
  private final long started;
  private final StallClock stall = new StallClock();
  private long lastReport;
  private int roundsAtLastReport;
  private ShotSweep.Strays strays = new ShotSweep.Strays(0, List.of());
  private List<String> common = List.of();

  RunMonitor(final Watchdog watchdog, final long now) {
    this.watchdog = watchdog;
    this.started = now;
    this.lastReport = now;
  }

  Optional<String> tick(
      final ServerWorld world,
      final Progress.Position position,
      final Supplier<Set<UUID>> stillFighting,
      final long now) {
    final long idle = stall.tick(position.roundsDone());
    if (Progress.due(now - lastReport)) {
      report(world, position, stillFighting.get(), now);
    }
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
                common,
                strays.examples()));
    return stop;
  }

  private void report(
      final ServerWorld world,
      final Progress.Position position,
      final Set<UUID> stillFighting,
      final long now) {
    final List<Entity> entities = new ArrayList<>();
    world.iterateEntities().forEach(entities::add);
    final Map<String, Integer> byType = census(entities);
    strays = ShotSweep.outliving(world, entities, stillFighting, NAMED);
    common = Census.top(byType, NAMED);
    Nightborn.LOGGER.info(
        Progress.line(
            position,
            Progress.rate(position.roundsDone() - roundsAtLastReport, now - lastReport),
            Census.total(byType),
            strays.count(),
            strays.examples(),
            common));
    lastReport = now;
    roundsAtLastReport = position.roundsDone();
  }

  private static Map<String, Integer> census(final List<Entity> entities) {
    final Map<String, Integer> byType = new TreeMap<>();
    for (final Entity entity : entities) {
      if (!(entity instanceof PlayerEntity)) {
        byType.merge(EntityType.getId(entity.getType()).toString(), 1, Integer::sum);
      }
    }
    return byType;
  }
}
