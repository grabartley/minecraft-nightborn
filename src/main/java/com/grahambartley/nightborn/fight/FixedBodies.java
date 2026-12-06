package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.core.CoreBoosts;
import com.grahambartley.nightborn.vampire.HealthShare;
import com.grahambartley.nightborn.vampire.Modifiers;
import com.grahambartley.nightborn.vampire.Vampires;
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

  public static boolean fixed(final LivingEntity entity) {
    return entity instanceof FixedBody;
  }

  public static void apply(final LivingEntity entity, final NightbornConfig config) {
    if (!(entity instanceof FixedBody body)) {
      return;
    }
    final boolean vampire = Vampires.isVampire(entity);
    HealthShare.across(
        entity,
        () -> {
          fix(
              entity,
              EntityAttributes.GENERIC_MAX_HEALTH,
              HEALTH,
              body.fixedHealth(config.mobs()),
              vampire ? CoreBoosts.DOUBLE_HEALTH : 0.0,
              0.0);
          fix(
              entity,
              EntityAttributes.GENERIC_ATTACK_DAMAGE,
              DAMAGE,
              body.fixedDamage(config.mobs()),
              0.0,
              vampire ? config.core().bareHandDamage() : 0.0);
        });
  }

  static OptionalDouble modifier(
      final OptionalDouble fixed, final double base, final double multiplier, final double added) {
    return fixed.isPresent()
        ? OptionalDouble.of(fixed.getAsDouble() / (1.0 + Math.max(0.0, multiplier)) - base - added)
        : fixed;
  }

  private static void fix(
      final LivingEntity entity,
      final RegistryEntry<EntityAttribute> attribute,
      final Identifier id,
      final OptionalDouble fixed,
      final double multiplier,
      final double added) {
    final OptionalDouble amount =
        modifier(fixed, Modifiers.defaultBase(entity, attribute), multiplier, added);
    if (amount.isPresent()) {
      Modifiers.set(entity, attribute, id, amount.getAsDouble(), Operation.ADD_VALUE);
    } else {
      Modifiers.remove(entity, attribute, id);
    }
  }
}
