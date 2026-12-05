package com.grahambartley.nightborn.guild;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import org.jetbrains.annotations.Nullable;

interface KitWielder extends GuildFighter, RangedAttackMob {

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

  default boolean standsOff() {
    return tactics().shoots();
  }
}
