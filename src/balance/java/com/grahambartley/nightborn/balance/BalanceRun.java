package com.grahambartley.nightborn.balance;

import com.google.gson.Gson;
import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.balance.mixin.ProjectileOwnerAccessor;
import com.grahambartley.nightborn.hold.Holds;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;

final class BalanceRun {

  private static final Gson GSON = new Gson();

  private final MinecraftServer server;
  private final List<Arena> arenas = new ArrayList<>();
  private final List<Integer> phases;
  private final long started = System.currentTimeMillis();
  private final Map<UUID, Boolean> heldBefore = new HashMap<>();
  private int phase;
  private boolean finished;
  private final Watchdog watchdog;
  private Optional<String> failure = Optional.empty();
  private long ticksSinceRound;
  private int lastRoundsDone;
  private long lastReport = System.currentTimeMillis();
  private int roundsAtLastReport;

  BalanceRun(
      final MinecraftServer server,
      final List<Matchup> matchups,
      final int rounds,
      final int skill,
      final Watchdog watchdog) {
    this.server = server;
    this.watchdog = watchdog;
    final ServerWorld world = server.getOverworld();
    quiet(server, world);
    for (int i = 0; i < matchups.size(); i++) {
      arenas.add(new Arena(world, matchups.get(i), i, rounds, skill));
    }
    phases =
        new ArrayList<>(
            new TreeSet<>(matchups.stream().map(m -> m.scene().timeOfDay()).toList())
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
    if (!guard()) {
      return;
    }
    if (current().stream().allMatch(Arena::done)) {
      current().forEach(Arena::close);
      phase++;
      if (phase < phases.size()) {
        openPhase();
      } else {
        finished = true;
        write();
        server.stop(false);
      }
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

  void staked(final LivingEntity vampire) {
    arenas.stream().filter(Arena::isOpen).forEach(arena -> arena.staked(vampire));
  }

  Optional<String> failure() {
    return failure;
  }

  private boolean guard() {
    final int done = arenas.stream().mapToInt(Arena::roundsDone).sum();
    final int wanted = arenas.stream().mapToInt(Arena::roundsWanted).sum();
    ticksSinceRound = done == lastRoundsDone ? ticksSinceRound + 1 : 0;
    lastRoundsDone = done;
    final long now = System.currentTimeMillis();
    if (!Progress.due(now - lastReport)) {
      return true;
    }
    final int entities = entities();
    final Set<UUID> fighting = new HashSet<>();
    arenas.stream().filter(Arena::isOpen).forEach(arena -> fighting.addAll(arena.fighterIds()));
    final int stray = strayShots(fighting);
    final double rate = (done - roundsAtLastReport) * 1000.0 / Math.max(1L, now - lastReport);
    Nightborn.LOGGER.info(
        "{}, most common {}",
        Progress.line(phase + 1, phases.size(), done, wanted, rate, entities),
        topTypes());
    lastReport = now;
    roundsAtLastReport = done;
    failure =
        watchdog.stop(new Watchdog.Reading(now - started, ticksSinceRound, stray, done, wanted));
    failure.ifPresent(
        reason -> {
          Nightborn.LOGGER.error(
              "[balance] stopped: {}. Most common entities: {}", reason, topTypes());
          finished = true;
          server.stop(false);
        });
    return failure.isEmpty();
  }

  private int strayShots(final Set<UUID> fighting) {
    int count = 0;
    for (final Entity entity : server.getOverworld().iterateEntities()) {
      if (entity instanceof ProjectileEntity shot
          && !StrayShots.fromRound(
              ((ProjectileOwnerAccessor) shot).nightborn$ownerUuid(), fighting)) {
        count++;
      }
    }
    return count;
  }

  private int entities() {
    int count = 0;
    for (final Entity entity : server.getOverworld().iterateEntities()) {
      if (!(entity instanceof PlayerEntity)) {
        count++;
      }
    }
    return count;
  }

  private String topTypes() {
    final Map<String, Integer> byType = new TreeMap<>();
    for (final Entity entity : server.getOverworld().iterateEntities()) {
      byType.merge(EntityType.getId(entity.getType()).toString(), 1, Integer::sum);
    }
    return byType.entrySet().stream()
        .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
        .limit(5)
        .map(entry -> entry.getKey() + "=" + entry.getValue())
        .toList()
        .toString();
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
    rules.get(GameRules.SHOW_DEATH_MESSAGES).set(false, server);
    server.setDifficulty(Difficulty.NORMAL, true);
    world.setWeather(Integer.MAX_VALUE, 0, false, false);
  }

  private static Map<String, Object> json(final RoundResult result) {
    final Map<String, Object> out = new LinkedHashMap<>();
    out.put("matchup", result.matchup());
    out.put("winner", result.winner().map(Side::name).orElse("DRAW"));
    out.put("ticks", result.ticks());
    out.put("blows", result.blows());
    out.put("tags", result.tags());
    out.put("downed", result.downs().downed());
    out.put("staked", result.downs().staked());
    out.put("rose", result.downs().rose());
    result.downs().secondsToStake().ifPresent(seconds -> out.put("secondsToStake", seconds));
    result.winnerHealth().ifPresent(health -> out.put("winnerHealth", health));
    out.put("measures", result.stats());
    return out;
  }

  private void write() {
    final List<RoundResult> results = new ArrayList<>();
    arenas.forEach(arena -> results.addAll(arena.results()));
    final BalanceReport report =
        new BalanceReport(arenas.stream().map(Arena::matchup).toList(), results);
    final Path dir = server.getRunDirectory();
    final StringBuilder lines = new StringBuilder();
    results.forEach(result -> lines.append(GSON.toJson(json(result))).append('\n'));
    try {
      Files.writeString(dir.resolve("balance-results.jsonl"), lines, StandardCharsets.UTF_8);
      Files.writeString(
          dir.resolve("balance-report.md"),
          report.markdown()
              + String.format(
                  "%nAll pass: %s. Took %d seconds.%n",
                  report.passes() ? "yes" : "no", (System.currentTimeMillis() - started) / 1000),
          StandardCharsets.UTF_8);
    } catch (final IOException e) {
      throw new IllegalStateException("Could not write the balance report", e);
    }
  }
}
