package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gun.GunSupply;
import com.grahambartley.nightborn.gun.Gunhand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import org.jetbrains.annotations.Nullable;

interface KitWielder extends GuildFighter, RangedAttackMob, Gunhand {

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

  @Override
  default void showGunwork(final String action, final boolean rightArm) {
    tactics().showGunwork(action, rightArm);
  }

  default boolean standsOff() {
    return tactics().shoots();
  }
}
