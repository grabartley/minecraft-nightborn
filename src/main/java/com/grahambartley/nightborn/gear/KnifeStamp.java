package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.config.GearSettings;
import com.grahambartley.nightborn.server.ServerConfigService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

public final class KnifeStamp {

  private KnifeStamp() {}

  static void register() {
    ServerEntityEvents.EQUIPMENT_CHANGE.register(
        (entity, slot, previous, current) -> {
          if (slot == EquipmentSlot.MAINHAND) {
            stamp(current, ServerConfigService.current().gear());
          }
        });
    ServerConfigService.onChange(
        (server, config) -> {
          for (final ServerWorld world : server.getWorlds()) {
            for (final Entity entity : world.iterateEntities()) {
              if (entity instanceof LivingEntity living) {
                stamp(living.getMainHandStack(), config.gear());
              }
            }
          }
        });
  }

  static void stamp(final ItemStack stack, final GearSettings gear) {
    if (!(stack.getItem() instanceof HuntingKnifeItem)) {
      return;
    }
    final AttributeModifiersComponent stats =
        HuntingKnifeItem.modifiers(gear.huntingKnifeDamage(), gear.huntingKnifeBlowTicks());
    if (!stats.equals(stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS))) {
      stack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, stats);
    }
  }
}
