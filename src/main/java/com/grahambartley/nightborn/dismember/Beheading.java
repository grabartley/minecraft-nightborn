package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.fight.BlowReading;
import com.grahambartley.nightborn.gore.GoreEvents;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.PowerReach;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Hand;

public final class Beheading {

  private Beheading() {}

  public static boolean onFatalBlow(
      final LivingEntity victim, final DamageSource source, final float amount) {
    if (victim.getWorld().isClient()) {
      return false;
    }
    final DynamicRegistryManager registries = victim.getWorld().getRegistryManager();
    final BodyState body = Dismemberment.state(victim);
    final SeverRules.Victim facts =
        new SeverRules.Victim(
            BodyRuleData.rule(registries, victim.getType()),
            victim instanceof PlayerEntity,
            victim.getMaxHealth(),
            victim.getHealth(),
            Holds.staggered(victim),
            body.cutRecently(victim.getWorld().getTime(), SeverRules.CUT_COOLDOWN_TICKS));
    if (!SeverRules.beheads(
            ServerConfigService.current().dismemberment(),
            facts,
            BlowReading.read(source, victim),
            source.getAttacker() instanceof PlayerEntity,
            PowerReach.pvp(victim),
            LastBlow.taken(victim, source, amount),
            victim.getRandom().nextDouble())
        || !SeverRules.headOff(
            BlowAim.aimed(victim, source, BodyZoneData.zones(registries), victim.getRandom()),
            body,
            Vampires.isVampire(victim),
            holdsTotem(victim))) {
      return false;
    }
    Dismemberment.sever(victim, BodyPart.HEAD, GoreEvents.sprayYaw(victim, source));
    return true;
  }

  static boolean holdsTotem(final LivingEntity victim) {
    for (final Hand hand : Hand.values()) {
      if (victim.getStackInHand(hand).isOf(Items.TOTEM_OF_UNDYING)) {
        return true;
      }
    }
    return false;
  }
}
