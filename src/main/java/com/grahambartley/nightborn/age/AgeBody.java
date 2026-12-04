package com.grahambartley.nightborn.age;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.blood.BloodCapacity;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.core.CoreBoosts;
import com.grahambartley.nightborn.vampire.HealthShare;
import com.grahambartley.nightborn.vampire.Modifiers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

public final class AgeBody {

  static final Identifier HEALTH = Identifier.of(Nightborn.MOD_ID, "age_health");
  static final Identifier DAMAGE = Identifier.of(Nightborn.MOD_ID, "age_damage");

  private AgeBody() {}

  public static void apply(final PlayerEntity vampire, final NightbornConfig config) {
    apply(vampire, AgeAttachment.get(vampire).rank(), config);
    BloodCapacity.setExtra(
        vampire,
        AgeGifts.of(AgeAttachment.get(vampire).rank(), config.age(), config.core().bareHandDamage())
            .bloodBar());
  }

  public static void apply(
      final LivingEntity vampire, final int rank, final NightbornConfig config) {
    final AgeGifts gifts = AgeGifts.of(rank, config.age(), config.core().bareHandDamage());
    HealthShare.across(
        vampire,
        () -> {
          Modifiers.set(
              vampire,
              EntityAttributes.GENERIC_MAX_HEALTH,
              HEALTH,
              gifts.healthModifier(
                  Modifiers.defaultBase(vampire, EntityAttributes.GENERIC_MAX_HEALTH),
                  CoreBoosts.DOUBLE_HEALTH),
              Operation.ADD_VALUE);
          Modifiers.set(
              vampire,
              EntityAttributes.GENERIC_ATTACK_DAMAGE,
              DAMAGE,
              gifts.damage(),
              Operation.ADD_VALUE);
        });
  }

  public static void remove(final PlayerEntity player) {
    Modifiers.remove(player, EntityAttributes.GENERIC_MAX_HEALTH, HEALTH);
    Modifiers.remove(player, EntityAttributes.GENERIC_ATTACK_DAMAGE, DAMAGE);
    Modifiers.clampHealth(player);
    BloodCapacity.setExtra(player, 0);
  }
}
