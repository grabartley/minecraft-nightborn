package com.grahambartley.nightborn.fight;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.player.PlayerEntity;

public final class AttackCharge {

  static final float STRONG = 0.9F;

  private static final Map<PlayerEntity, Float> CHARGES = new WeakHashMap<>();

  private AttackCharge() {}

  public static void record(final PlayerEntity player) {
    CHARGES.put(player, player.getAttackCooldownProgress(0.5F));
  }

  public static float of(final PlayerEntity player) {
    return CHARGES.getOrDefault(player, 1.0F);
  }

  public static boolean strong(final float charge) {
    return charge > STRONG;
  }
}
