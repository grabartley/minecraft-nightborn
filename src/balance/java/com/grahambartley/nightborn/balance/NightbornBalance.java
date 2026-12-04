package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.gear.Staking;
import com.grahambartley.nightborn.skill.PowerCastEvents;
import java.util.Objects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class NightbornBalance implements ModInitializer {

  static final String ROUNDS = "nightborn.balance.rounds";
  static final String MINUTES = "nightborn.balance.minutes";

  private BalanceRun run;

  @Override
  public void onInitialize() {
    if (System.getProperty(ROUNDS) == null) {
      return;
    }
    ServerLifecycleEvents.SERVER_STARTED.register(
        server ->
            run =
                new BalanceRun(
                    server,
                    Matchup.chosen(System.getProperty("nightborn.balance.matchups")),
                    Integer.getInteger(ROUNDS, 20),
                    Integer.getInteger("nightborn.balance.skill", Reflex.DEFAULT_SKILL),
                    Watchdog.of(
                        Objects.requireNonNull(
                            Long.getLong(MINUTES), MINUTES + " sets the run's time limit"))));
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          if (run != null && run.failure().isPresent()) {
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
    PowerCastEvents.CAST.register(
        (caster, power) -> {
          if (run != null) {
            run.cast(caster, power.toString());
          }
        });
  }
}
