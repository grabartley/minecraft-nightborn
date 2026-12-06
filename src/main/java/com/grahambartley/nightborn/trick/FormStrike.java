package com.grahambartley.nightborn.trick;

import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

final class FormStrike {

  static final int STRIKE_WEAR = 2;

  private FormStrike() {}

  static void strike(
      final ServerWorld world,
      final LivingEntity holder,
      final LivingEntity target,
      final ItemStack stack,
      final FormStats form) {
    final EntityAttributeInstance range =
        holder.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
    final double reach =
        range == null
            ? ChangeRules.strikeReach(ChangeRules.PLAIN_REACH, 0.0, form.changeStrike().reach())
            : ChangeRules.strikeReach(
                range.getValue(),
                Optional.ofNullable(range.getModifier(FormModifiers.REACH_ID))
                    .map(EntityAttributeModifier::value)
                    .orElse(0.0),
                form.changeStrike().reach());
    if (!ChangeRules.inReach(target.getBoundingBox().squaredMagnitude(holder.getEyePos()), reach)) {
      return;
    }
    TrickHits.strike(world, holder, target, stack, form.changeStrike().damage(), STRIKE_WEAR);
  }
}
