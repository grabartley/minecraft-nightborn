package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.mob.Prey;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.NightbornDamage;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

public final class StrikeHealing {

  private StrikeHealing() {}

  public static boolean heals(
      final boolean vampire,
      final boolean direct,
      final boolean emptyHand,
      final boolean bite,
      final boolean drinkable) {
    return vampire && direct && emptyHand && !bite && drinkable;
  }

  public static float healed(final float dealt, final int percent) {
    return Math.max(0.0F, dealt) * Math.max(0, percent) / 100.0F;
  }

  public static float dealt(final float before, final float after) {
    return Math.max(0.0F, before - Math.max(0.0F, after));
  }

  public static void struck(
      final LivingEntity victim, final DamageSource source, final float dealt) {
    if (dealt > 0.0F
        && source.getAttacker() instanceof LivingEntity vampire
        && heals(
            Vampires.isVampire(vampire),
            source.isDirect(),
            vampire.getMainHandStack().isEmpty(),
            source.isOf(NightbornDamage.BITE),
            Prey.hasDrinkableBlood(victim))) {
      vampire.heal(healed(dealt, ServerConfigService.current().core().strikeHealPercent()));
    }
  }
}
