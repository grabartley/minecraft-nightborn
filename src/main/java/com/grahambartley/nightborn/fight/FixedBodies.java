package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.config.MobSettings;
import com.grahambartley.nightborn.vampire.HealthShare;
import com.grahambartley.nightborn.vampire.Modifiers;
import java.util.OptionalDouble;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public final class FixedBodies {

  static final Identifier HEALTH = Identifier.of(Nightborn.MOD_ID, "fixed_health");
  static final Identifier DAMAGE = Identifier.of(Nightborn.MOD_ID, "fixed_damage");

  private FixedBodies() {}

  public static void apply(final LivingEntity entity, final MobSettings settings) {
    if (!(entity instanceof FixedBody body)) {
      return;
    }
    HealthShare.across(
        entity,
        () -> {
          fix(entity, EntityAttributes.GENERIC_MAX_HEALTH, HEALTH, body.fixedHealth(settings));
          fix(entity, EntityAttributes.GENERIC_ATTACK_DAMAGE, DAMAGE, body.fixedDamage(settings));
        });
  }

  public static OptionalDouble healthModifier(
      final LivingEntity entity, final MobSettings settings) {
    return entity instanceof FixedBody body
        ? modifier(
            body.fixedHealth(settings),
            Modifiers.defaultBase(entity, EntityAttributes.GENERIC_MAX_HEALTH))
        : OptionalDouble.empty();
  }

  static OptionalDouble modifier(final OptionalDouble fixed, final double base) {
    return fixed.isPresent() ? OptionalDouble.of(fixed.getAsDouble() - base) : fixed;
  }

  private static void fix(
      final LivingEntity entity,
      final RegistryEntry<EntityAttribute> attribute,
      final Identifier id,
      final OptionalDouble fixed) {
    final OptionalDouble amount = modifier(fixed, Modifiers.defaultBase(entity, attribute));
    if (amount.isPresent()) {
      Modifiers.set(entity, attribute, id, amount.getAsDouble(), Operation.ADD_VALUE);
    } else {
      Modifiers.remove(entity, attribute, id);
    }
  }
}
