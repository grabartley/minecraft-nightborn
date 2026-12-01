package com.grahambartley.nightborn.rank;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.vampire.Modifiers;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.Identifier;

public final class RankBody {

  static final Identifier HEALTH = Identifier.of(Nightborn.MOD_ID, "rank_health");

  private RankBody() {}

  public static void apply(final LivingEntity hunter) {
    Modifiers.set(
        hunter,
        EntityAttributes.GENERIC_MAX_HEALTH,
        HEALTH,
        GuildRanks.gifts(hunter).health(),
        Operation.ADD_VALUE);
    Modifiers.clampHealth(hunter);
  }

  public static float strike(final DamageSource source, final Entity target, final float damage) {
    return source.getAttacker() instanceof LivingEntity hunter
        ? damage
            + GuildRanks.gifts(hunter)
                .against(Vampires.isVampire(target), source.isIn(DamageTypeTags.IS_PROJECTILE))
        : damage;
  }
}
