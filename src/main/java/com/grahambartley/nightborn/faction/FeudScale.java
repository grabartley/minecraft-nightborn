package com.grahambartley.nightborn.faction;

import com.grahambartley.nightborn.boss.ArenaFighter;
import com.grahambartley.nightborn.boss.BossFightPlan;
import com.grahambartley.nightborn.config.CombatSettings;
import com.grahambartley.nightborn.gear.Staking;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.NightbornDamage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.jetbrains.annotations.Nullable;

public final class FeudScale {

  static final int WHOLE = 100;

  private FeudScale() {}

  public static int percent(
      final Feud.Side attacker, final Feud.Side victim, final CombatSettings settings) {
    if (attacker == Feud.Side.HUNTERS && victim == Feud.Side.VAMPIRES) {
      return settings.feudDamageToVampires();
    }
    if (attacker == Feud.Side.VAMPIRES && victim == Feud.Side.HUNTERS) {
      return settings.feudDamageToHunters();
    }
    return WHOLE;
  }

  public static int percent(
      final Feud.Side attacker,
      final Feud.Side victim,
      final CombatSettings settings,
      final boolean exempt) {
    return exempt ? WHOLE : percent(attacker, victim, settings);
  }

  public static float scaled(final float amount, final int percent) {
    return amount * percent / WHOLE;
  }

  public static float scale(
      final LivingEntity victim, final DamageSource source, final float amount) {
    if (Staking.staked(source) || source.isOf(NightbornDamage.BITE)) {
      return amount;
    }
    return scaled(
        amount,
        percent(
            Feud.sideOrOwner(source.getAttacker()),
            Feud.side(victim),
            ServerConfigService.current().combat(),
            exempt(source.getAttacker()) || exempt(victim)));
  }

  static boolean exempt(@Nullable final Entity entity) {
    return entity instanceof ArenaFighter fighter
        && fighter.plan().map(BossFightPlan::feudExempt).orElse(false);
  }
}
