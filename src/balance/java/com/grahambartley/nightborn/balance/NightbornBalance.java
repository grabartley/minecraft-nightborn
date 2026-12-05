package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.gear.HandCrossbowEvents;
import com.grahambartley.nightborn.gear.Staking;
import com.grahambartley.nightborn.skill.PowerCastEvents;
import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class NightbornBalance implements ModInitializer {

  static final String HAND_CROSSBOW_SHOT = "hand crossbow shot";
  static final String HAND_CROSSBOW_INTERRUPT = "hand crossbow interrupt";

  static final String ROUNDS = "nightborn.balance.rounds";
  static final String MINUTES = "nightborn.balance.minutes";

  private BalanceRun run;
  private Optional<ShardGroup> group = Optional.empty();

  @Override
  public void onInitialize() {
    if (System.getProperty(ROUNDS) == null) {
      return;
    }
    final int shards = Math.max(1, Integer.getInteger(ShardCommand.SHARDS, 1));
    final int shard = Integer.getInteger(ShardCommand.SHARD, 0);
    final long deadline =
        shard == 0
            ? Watchdog.deadline(
                ManagementFactory.getRuntimeMXBean().getStartTime(),
                Objects.requireNonNull(
                    Long.getLong(MINUTES), MINUTES + " sets the run's time limit"))
            : Long.getLong(ShardCommand.DEADLINE, 0L);
    if (shard == 0 && shards > 1) {
      group = Optional.of(ShardGroup.start(Path.of(""), shards, deadline));
    } else if (shard > 0) {
      ShardGroup.followParent(Long.getLong(ShardCommand.PARENT, -1L));
    }
    final List<Matchup> matchups = Matchup.chosen(System.getProperty("nightborn.balance.matchups"));
    ServerLifecycleEvents.SERVER_STARTED.register(
        server ->
            run =
                new BalanceRun(
                    server,
                    new BalanceRun.Plan(
                        matchups,
                        ShardPlan.slots(matchups, Integer.getInteger(ROUNDS, 20), shards, shard),
                        shard == 0,
                        group,
                        deadline),
                    Integer.getInteger("nightborn.balance.skill", Reflex.DEFAULT_SKILL),
                    Watchdog.of(deadline - System.currentTimeMillis())));
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          if (run != null && run.failure().isPresent()) {
            group.ifPresent(ShardGroup::stop);
            Runtime.getRuntime().halt(1);
          }
        });
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (run != null) {
            run.tick();
          }
        });
    ServerLivingEntityEvents.ALLOW_DAMAGE.register(
        (entity, source, amount) -> {
          if (run != null) {
            run.beforeDamage(entity);
          }
          return true;
        });
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, baseDamage, taken, blocked) -> {
          if (run != null) {
            run.afterDamage(entity, source, taken);
          }
        });
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> {
          if (run != null && Staking.staked(source)) {
            run.staked(entity);
          }
        });
    HandCrossbowEvents.SHOT.register(
        (shooter, projectile) -> {
          if (run != null) {
            run.used(shooter, HAND_CROSSBOW_SHOT);
          }
        });
    HandCrossbowEvents.INTERRUPTED.register(
        (shooter, victim) -> {
          if (run != null) {
            run.used(shooter, HAND_CROSSBOW_INTERRUPT);
          }
        });
    PowerCastEvents.CAST.register(
        (caster, power) -> {
          if (run != null) {
            run.cast(caster, power.toString());
          }
        });
  }
}
