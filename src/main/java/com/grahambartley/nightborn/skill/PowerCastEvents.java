package com.grahambartley.nightborn.skill;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

public final class PowerCastEvents {

  @FunctionalInterface
  public interface Cast {
    void cast(LivingEntity caster, Identifier power);
  }

  public static final Event<Cast> CAST =
      EventFactory.createArrayBacked(
          Cast.class,
          listeners ->
              (caster, power) -> {
                for (final Cast listener : listeners) {
                  listener.cast(caster, power);
                }
              });

  private PowerCastEvents() {}
}
