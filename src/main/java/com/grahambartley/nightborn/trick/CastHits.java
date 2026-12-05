package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.hold.HoldKind;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.occult.MistForm;
import com.grahambartley.nightborn.skill.PowerReach;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

final class CastHits {

  private CastHits() {}

  static CastRules.Hit land(
      final ServerWorld world,
      final LivingEntity owner,
      final LivingEntity target,
      final ItemStack weapon,
      final TrickForms forms) {
    final TrickCast cast = forms.cast().orElseThrow();
    final CastRules.Hit hit =
        CastRules.hit(
            MistForm.on(target), Vampires.isVampire(target), PowerReach.touches(owner, target));
    if (hit == CastRules.Hit.PASS) {
      return hit;
    }
    final DamageSource source =
        owner instanceof PlayerEntity player
            ? owner.getDamageSources().playerAttack(player)
            : owner.getDamageSources().mobAttack(owner);
    final float damage =
        EnchantmentHelper.getDamage(world, weapon, target, source, forms.longForm().damage());
    final boolean[] landed = {false};
    TrickBlows.following(
        owner, TrickBlows.Kind.STRIKE, () -> landed[0] = target.damage(source, damage));
    if (landed[0]) {
      EnchantmentHelper.onTargetDamaged(world, target, source);
      if (owner.getMainHandStack() == weapon) {
        weapon.damage(1, owner, EquipmentSlot.MAINHAND);
      }
    }
    cast.bite().ifPresent(sound -> TrickCasts.play(target, sound));
    if (hit == CastRules.Hit.BIND) {
      Grounding.start(target, cast.holdTicks());
      Holds.hold(owner, target, HoldKind.PIN, cast.holdTicks());
      cast.drag().ifPresent(sound -> TrickCasts.play(target, sound));
    }
    return hit;
  }
}
