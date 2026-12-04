package com.grahambartley.nightborn.fight;

import java.util.OptionalDouble;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.entry.RegistryEntry;

public final class StrikeReach {

  static final RegistryEntry<EntityAttribute> REACH =
      EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE;

  private StrikeReach() {}

  public static DefaultAttributeContainer.Builder addTo(
      final DefaultAttributeContainer.Builder builder) {
    return builder.add(REACH);
  }

  public static boolean strikes(
      final OptionalDouble reach, final double squaredDistance, final boolean natural) {
    return reach.isPresent()
        ? squaredDistance < reach.getAsDouble() * reach.getAsDouble()
        : natural;
  }

  public static boolean inReach(
      final MobEntity mob, final LivingEntity target, final boolean natural) {
    if (!mob.getAttributes().hasAttribute(REACH)) {
      return natural;
    }
    return strikes(
        OptionalDouble.of(mob.getAttributeValue(REACH)),
        target.getBoundingBox().squaredMagnitude(mob.getEyePos()),
        natural);
  }
}
