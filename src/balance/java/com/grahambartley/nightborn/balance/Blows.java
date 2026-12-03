package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.vampire.NightbornDamage;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;

final class Blows {

  private Blows() {}

  static boolean melee(final DamageSource source) {
    return source.isDirect()
        && (source.isOf(DamageTypes.MOB_ATTACK)
            || source.isOf(DamageTypes.MOB_ATTACK_NO_AGGRO)
            || source.isOf(DamageTypes.PLAYER_ATTACK)
            || source.isOf(NightbornDamage.BITE));
  }
}
