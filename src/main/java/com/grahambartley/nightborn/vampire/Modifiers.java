package com.grahambartley.nightborn.vampire;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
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

  @SuppressWarnings("unchecked")
  public static double defaultBase(
      final LivingEntity entity, final RegistryEntry<EntityAttribute> attribute) {
    final EntityType<? extends LivingEntity> type =
        (EntityType<? extends LivingEntity>) entity.getType();
    return DefaultAttributeRegistry.hasDefinitionFor(type)
            && DefaultAttributeRegistry.get(type).has(attribute)
        ? DefaultAttributeRegistry.get(type).getBaseValue(attribute)
        : entity.getAttributeBaseValue(attribute);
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
