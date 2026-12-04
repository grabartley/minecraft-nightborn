package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.config.GearSettings;
import com.grahambartley.nightborn.server.ServerConfigService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public final class KnifeStamp {

  private KnifeStamp() {}

  static void register() {
    ServerEntityEvents.EQUIPMENT_CHANGE.register(
        (entity, slot, previous, current) -> {
          if (slot == EquipmentSlot.MAINHAND) {
            stamp(current, ServerConfigService.current().gear());
          }
        });
  }

  public static void restamp(final LivingEntity entity) {
    stamp(entity.getMainHandStack(), ServerConfigService.current().gear());
  }

  static void stamp(final ItemStack stack, final GearSettings gear) {
    if (stack.getItem() instanceof HuntingKnifeItem) {
      stack.set(
          DataComponentTypes.ATTRIBUTE_MODIFIERS,
          HuntingKnifeItem.modifiers(gear.huntingKnifeDamage(), gear.huntingKnifeBlowTicks()));
    }
  }
}
