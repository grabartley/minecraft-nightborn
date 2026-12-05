package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.hold.Holds;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;

final class BalanceRun {

  record Plan(
      List<Matchup> matchups,
      List<ShardPlan.Slot> slots,
      boolean reports,
      Optional<ShardGroup> group,
      long deadline) {}

  private final MinecraftServer server;
  private final List<Arena> arenas = new ArrayList<>();
  private final List<Integer> phases;
  private final Plan plan;
  private final long started = System.currentTimeMillis();
  private final Map<UUID, Boolean> heldBefore = new HashMap<>();
  private int phase;
  private boolean finished;
  private final RunMonitor monitor;
  private Optional<String> failure = Optional.empty();

  BalanceRun(
      final MinecraftServer server, final Plan plan, final int skill, final Watchdog watchdog) {
    this.server = server;
    this.plan = plan;
    this.monitor = new RunMonitor(watchdog, started);
    final ServerWorld world = server.getOverworld();
    quiet(server, world);
    for (int i = 0; i < plan.slots().size(); i++) {
      final ShardPlan.Slot slot = plan.slots().get(i);
      arenas.add(new Arena(world, slot.matchup(), i, slot.rounds(), skill));
    }
    phases =
        new ArrayList<>(
            new TreeSet<>(
                    plan.slots().stream().map(slot -> slot.matchup().scene().timeOfDay()).toList())
                .descendingSet());
    openPhase();
    server.getTickManager().startSprint(Integer.MAX_VALUE);
  }

  void tick() {
    if (finished) {
      return;
    }
    server.getOverworld().setTimeOfDay(phases.isEmpty() ? 0 : phases.get(phase));
    arenas.forEach(Arena::tick);
    if (current().stream().allMatch(Arena::done)) {
      current().forEach(Arena::close);
      phase++;
      if (phase < phases.size()) {
        openPhase();
      } else {
        finished = true;
        failure = write();
        server.stop(false);
        return;
      }
    }
    failure =
        monitor.tick(
            server.getOverworld(),
            new Progress.Position(
                Math.min(phase + 1, phases.size()),
                phases.size(),
                arenas.stream().mapToInt(Arena::roundsDone).sum(),
                arenas.stream().mapToInt(Arena::roundsWanted).sum()),
            this::stillFighting,
            System.currentTimeMillis());
    if (failure.isPresent()) {
      finished = true;
      server.stop(false);
    }
  }

  void beforeDamage(final LivingEntity victim) {
    heldBefore.put(victim.getUuid(), Holds.still(victim));
  }

  void afterDamage(final LivingEntity victim, final DamageSource source, final float taken) {
    final boolean held = Boolean.TRUE.equals(heldBefore.remove(victim.getUuid()));
    arenas.stream().filter(Arena::isOpen).forEach(arena -> arena.hurt(victim, source, taken, held));
  }

  void cast(final LivingEntity caster, final String power) {
    arenas.stream().filter(Arena::isOpen).forEach(arena -> arena.cast(caster, power));
  }

  void used(final LivingEntity user, final String gear) {
    arenas.stream().filter(Arena::isOpen).forEach(arena -> arena.used(user, gear));
  }

  void staked(final LivingEntity vampire) {
    arenas.stream().filter(Arena::isOpen).forEach(arena -> arena.staked(vampire));
  }

  Optional<String> failure() {
    return failure;
  }

  private Set<UUID> stillFighting() {
    final Set<UUID> fighting = new HashSet<>();
    arenas.stream().filter(Arena::isOpen).forEach(arena -> fighting.addAll(arena.fighterIds()));
    return fighting;
  }

  private List<Arena> current() {
    if (phases.isEmpty()) {
      return List.of();
    }
    final int time = phases.get(phase);
    return arenas.stream().filter(arena -> arena.matchup().scene().timeOfDay() == time).toList();
  }

  private void openPhase() {
    server.getOverworld().setTimeOfDay(phases.isEmpty() ? 0 : phases.get(phase));
    current().forEach(Arena::open);
  }

  private static void quiet(final MinecraftServer server, final ServerWorld world) {
    final GameRules rules = world.getGameRules();
    rules.get(GameRules.DO_MOB_SPAWNING).set(false, server);
    rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
    rules.get(GameRules.DO_WEATHER_CYCLE).set(false, server);
    rules.get(GameRules.DO_PATROL_SPAWNING).set(false, server);
    rules.get(GameRules.DO_TRADER_SPAWNING).set(false, server);
    rules.get(GameRules.DO_MOB_LOOT).set(false, server);
    rules.get(GameRules.RANDOM_TICK_SPEED).set(0, server);
    rules.get(GameRules.SHOW_DEATH_MESSAGES).set(false, server);
    server.setDifficulty(Difficulty.NORMAL, true);
    world.setWeather(Integer.MAX_VALUE, 0, false, false);
    world.savingDisabled = true;
  }

  private Optional<String> write() {
    final List<RoundResult> results = new ArrayList<>();
    arenas.forEach(arena -> results.addAll(arena.results()));
    final Path dir = server.getRunDirectory();
    if (plan.group().isPresent()) {
      final Optional<String> shardFailure = plan.group().get().await(plan.deadline());
      if (shardFailure.isPresent()) {
        Nightborn.LOGGER.error("[balance] stopped: {}", shardFailure.get());
        return shardFailure;
      }
      results.addAll(plan.group().get().results());
    }
    final StringBuilder lines = new StringBuilder();
    results.forEach(result -> lines.append(RoundJson.write(result)).append('\n'));
    try {
      Files.writeString(dir.resolve(ShardGroup.RESULTS), lines, StandardCharsets.UTF_8);
      if (plan.reports()) {
        final BalanceReport report = new BalanceReport(plan.matchups(), results);
        Files.writeString(
            dir.resolve("balance-report.md"),
            report.markdown()
                + String.format(
                    "%nAll pass: %s. Took %d seconds.%n",
                    report.passes() ? "yes" : "no",
                    (System.currentTimeMillis()
                            - ManagementFactory.getRuntimeMXBean().getStartTime())
                        / 1000),
            StandardCharsets.UTF_8);
      }
    } catch (final IOException e) {
      throw new IllegalStateException("Could not write the balance report", e);
    }
    return Optional.empty();
  }
}
