package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gear.HunterWeapons;
import com.grahambartley.nightborn.gear.RareDrop;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameRules;

public final class KitRareDrops {

  private KitRareDrops() {}

  static void register() {
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> {
          if (entity instanceof GuildFighter fighter
              && entity.getWorld().getGameRules().getBoolean(GameRules.DO_MOB_LOOT)) {
            drop(entity, fighter);
          }
        });
  }

  private static void drop(final LivingEntity entity, final GuildFighter fighter) {
    Stream.concat(fighter.carriedRare().map(KitRare::item).stream(), fighter.carriedGun().stream())
        .flatMap(id -> GuildData.item(id).stream())
        .forEach(
            item -> {
              final ItemStack weapon = new ItemStack(item);
              HunterWeapons.of(entity.getRegistryManager(), weapon)
                  .drop()
                  .ifPresent(drop -> roll(entity, weapon, drop, entity.getRandom()));
            });
  }

  private static void roll(
      final LivingEntity entity, final ItemStack weapon, final RareDrop drop, final Random random) {
    if (drop.dropsWeapon(random.nextFloat())) {
      weapon.set(
          DataComponentTypes.DAMAGE, drop.damageLeft(weapon.getMaxDamage(), random.nextFloat()));
      entity.dropStack(weapon);
    }
    if (drop.dropsPattern(random.nextFloat())) {
      drop.pattern().flatMap(GuildData::item).map(ItemStack::new).ifPresent(entity::dropStack);
    }
  }
}
