package com.grahambartley.nightborn.vampire;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public final class Modifiers {

  private Modifiers() {}

  public static void set(
      final LivingEntity entity,
      final RegistryEntry<EntityAttribute> attribute,
      final Identifier id,
      final double value,
      final EntityAttributeModifier.Operation operation) {
    final EntityAttributeInstance instance = entity.getAttributeInstance(attribute);
    if (instance == null) {
      return;
    }
    if (value == 0.0) {
      instance.removeModifier(id);
      return;
    }
    final EntityAttributeModifier current = instance.getModifier(id);
    if (current != null && current.value() == value && current.operation() == operation) {
      return;
    }
    instance.overwritePersistentModifier(new EntityAttributeModifier(id, value, operation));
  }

  public static void rebase(
      final LivingEntity entity,
      final RegistryEntry<EntityAttribute> attribute,
      final double value) {
    final EntityAttributeInstance instance = entity.getAttributeInstance(attribute);
    if (instance != null && instance.getBaseValue() != value) {
      instance.setBaseValue(value);
    }
  }

  public static void keepingHealthShare(final LivingEntity entity, final Runnable change) {
    final float share = healthShare(entity.getHealth(), entity.getMaxHealth());
    change.run();
    entity.setHealth(share * entity.getMaxHealth());
  }

  static float healthShare(final float health, final float maxHealth) {
    return maxHealth <= 0.0F ? 1.0F : Math.max(0.0F, Math.min(1.0F, health / maxHealth));
  }

  public static void clampHealth(final LivingEntity entity) {
    if (entity.getHealth() > entity.getMaxHealth()) {
      entity.setHealth(entity.getMaxHealth());
    }
  }

  public static void remove(
      final LivingEntity entity,
      final RegistryEntry<EntityAttribute> attribute,
      final Identifier id) {
    final EntityAttributeInstance instance = entity.getAttributeInstance(attribute);
    if (instance != null) {
      instance.removeModifier(id);
    }
  }
}
