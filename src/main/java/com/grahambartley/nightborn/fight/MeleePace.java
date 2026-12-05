package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.core.CoreBoosts;
import com.grahambartley.nightborn.guild.GuildFighter;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;

public final class MeleePace {

  static final double TICKS_PER_SECOND = 20.0;

  private MeleePace() {}

  public static int cooldown(
      final boolean vampire,
      final boolean emptyHand,
      final boolean guild,
      final double weaponSpeed,
      final int strikeTicks,
      final int baseTicks) {
    if (vampire && emptyHand) {
      return strikeTicks;
    }
    return vampire || guild ? ticks(weaponSpeed) : baseTicks;
  }

  public static int ticks(final double strikesPerSecond) {
    return strikesPerSecond <= 0.0
        ? (int) TICKS_PER_SECOND
        : Math.max(1, (int) Math.round(TICKS_PER_SECOND / strikesPerSecond));
  }

  public static int remaining(final int pace, final int age, final int lastAttack) {
    return Math.clamp(pace - (age - lastAttack), 0, pace);
  }

  public static double speed(final double fistSpeed, final double weaponModifiers) {
    return fistSpeed + weaponModifiers;
  }

  public static int cooldown(final MobEntity mob, final int baseTicks) {
    return cooldown(
        Vampires.isVampire(mob),
        mob.getMainHandStack().isEmpty(),
        mob instanceof GuildFighter,
        speed(CoreBoosts.FIST_SPEED, weaponModifiers(mob.getMainHandStack())),
        ServerConfigService.current().core().strikeTicks(),
        baseTicks);
  }

  private static double weaponModifiers(final ItemStack stack) {
    final double[] total = {0.0};
    stack.applyAttributeModifiers(
        EquipmentSlot.MAINHAND,
        (attribute, modifier) -> {
          if (attribute.equals(EntityAttributes.GENERIC_ATTACK_SPEED)
              && modifier.operation() == EntityAttributeModifier.Operation.ADD_VALUE) {
            total[0] += modifier.value();
          }
        });
    return total[0];
  }
}
