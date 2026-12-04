package com.grahambartley.nightborn.faction;

import com.grahambartley.nightborn.config.CombatSettings;
import com.grahambartley.nightborn.gear.Staking;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.NightbornDamage;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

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
            ServerConfigService.current().combat()));
  }
}
