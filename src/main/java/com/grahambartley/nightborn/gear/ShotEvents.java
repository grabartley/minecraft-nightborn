package com.grahambartley.nightborn.gear;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;

public final class ShotEvents {

  public static final Event<Shot> SHOT =
      EventFactory.createArrayBacked(
          Shot.class,
          listeners ->
              (shooter, weapon) -> {
                for (final Shot listener : listeners) {
                  listener.shot(shooter, weapon);
                }
              });

  public static final Event<Interrupted> INTERRUPTED =
      EventFactory.createArrayBacked(
          Interrupted.class,
          listeners ->
              (shooter, victim, weapon) -> {
                for (final Interrupted listener : listeners) {
                  listener.interrupted(shooter, victim, weapon);
                }
              });

  @FunctionalInterface
  public interface Shot {
    void shot(LivingEntity shooter, Item weapon);
  }

  @FunctionalInterface
  public interface Interrupted {
    void interrupted(LivingEntity shooter, LivingEntity victim, Item weapon);
  }

  private ShotEvents() {}
}
