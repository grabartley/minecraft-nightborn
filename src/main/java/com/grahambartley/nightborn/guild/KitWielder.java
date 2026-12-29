package com.grahambartley.nightborn.guild;

import com.grahambartley.shared.guns.api.GunHolder;
import com.grahambartley.shared.guns.api.GunSupply;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import org.jetbrains.annotations.Nullable;

interface KitWielder extends GuildFighter, RangedAttackMob, GunHolder {

  CarriedKit carried();

  HunterTactics<?> tactics();

  @Override
  @Nullable
  default HunterKit carriedKit() {
    return carried().kit();
  }

  @Override
  default KitBelt belt() {
    return carried().belt();
  }

  @Override
  default boolean carriesStake() {
    return tactics().carriesStake();
  }

  @Override
  default void drawStake() {
    tactics().drawStake();
  }

  @Override
  default void shootAt(final LivingEntity target, final float pullProgress) {
    tactics().shoot();
  }

  @Override
  default GunSupply gunSupply() {
    return tactics().gunSupply();
  }

  default void showGunwork(final String clip, final String action) {
    tactics().showGunwork(clip, action);
  }

  default boolean standsOff() {
    return tactics().shoots();
  }
}
