package com.grahambartley.nightborn.trick;

import java.util.Optional;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

final class FormStrike {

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
    final DamageSource source =
        holder instanceof PlayerEntity player
            ? holder.getDamageSources().playerAttack(player)
            : holder.getDamageSources().mobAttack(holder);
    final float damage =
        EnchantmentHelper.getDamage(world, stack, target, source, form.changeStrike().damage());
    final boolean[] landed = {false};
    TrickBlows.following(
        holder, TrickBlows.Kind.STRIKE, () -> landed[0] = target.damage(source, damage));
    if (landed[0]) {
      EnchantmentHelper.onTargetDamaged(world, target, source);
      stack.damage(2, holder, EquipmentSlot.MAINHAND);
    }
  }
}
