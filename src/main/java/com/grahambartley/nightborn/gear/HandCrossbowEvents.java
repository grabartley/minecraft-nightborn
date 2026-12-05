package com.grahambartley.nightborn.gear;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;

public final class HandCrossbowEvents {

  public static final Event<Shot> SHOT =
      EventFactory.createArrayBacked(
          Shot.class,
          listeners ->
              (shooter, projectile) -> {
                for (final Shot listener : listeners) {
                  listener.shot(shooter, projectile);
                }
              });

  public static final Event<Interrupted> INTERRUPTED =
      EventFactory.createArrayBacked(
          Interrupted.class,
          listeners ->
              (shooter, victim) -> {
                for (final Interrupted listener : listeners) {
                  listener.interrupted(shooter, victim);
                }
              });

  @FunctionalInterface
  public interface Shot {
    void shot(LivingEntity shooter, ProjectileEntity projectile);
  }

  @FunctionalInterface
  public interface Interrupted {
    void interrupted(LivingEntity shooter, LivingEntity victim);
  }

  private HandCrossbowEvents() {}
}
