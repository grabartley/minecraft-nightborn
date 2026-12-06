package com.grahambartley.nightborn.trick;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

final class TrickHits {

  private TrickHits() {}

  static boolean strike(
      final ServerWorld world,
      final LivingEntity holder,
      final LivingEntity target,
      final ItemStack weapon,
      final float base,
      final int wear) {
    final DamageSource source =
        holder instanceof PlayerEntity player
            ? holder.getDamageSources().playerAttack(player)
            : holder.getDamageSources().mobAttack(holder);
    final float damage = EnchantmentHelper.getDamage(world, weapon, target, source, base);
    final boolean[] landed = {false};
    TrickBlows.following(
        holder, TrickBlows.Kind.STRIKE, () -> landed[0] = target.damage(source, damage));
    if (landed[0]) {
      EnchantmentHelper.onTargetDamaged(world, target, source);
      weapon.damage(wear, holder, EquipmentSlot.MAINHAND);
    }
    return landed[0];
  }
}
