package com.grahambartley.nightborn.vampire;

import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;

public final class BodyBases {

  static final List<RegistryEntry<EntityAttribute>> BODY =
      List.of(EntityAttributes.GENERIC_MAX_HEALTH, EntityAttributes.GENERIC_ATTACK_DAMAGE);

  private BodyBases() {}

  public static boolean stale(final double saved, final double current) {
    return Double.compare(saved, current) != 0;
  }

  public static void restore(final LivingEntity entity, final Runnable refit) {
    HealthShare.across(
        entity,
        () -> {
          for (final RegistryEntry<EntityAttribute> attribute : BODY) {
            final EntityAttributeInstance instance = entity.getAttributeInstance(attribute);
            final double current = Modifiers.defaultBase(entity, attribute);
            if (instance != null && stale(instance.getBaseValue(), current)) {
              instance.setBaseValue(current);
            }
          }
          refit.run();
        });
  }
}
