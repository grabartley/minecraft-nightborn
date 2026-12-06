package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.gear.HunterWeapons;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.server.world.ServerWorld;

public final class TrickStamp {

  private TrickStamp() {}

  static void register() {
    ServerEntityEvents.EQUIPMENT_CHANGE.register(
        (entity, slot, previous, current) -> {
          if (slot == EquipmentSlot.MAINHAND) {
            stamp(current, entity.getRegistryManager());
          }
        });
    ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(
        (server, resources, success) -> {
          for (final ServerWorld world : server.getWorlds()) {
            for (final Entity entity : world.iterateEntities()) {
              if (entity instanceof LivingEntity living) {
                stamp(living.getMainHandStack(), server.getRegistryManager());
              }
            }
          }
        });
  }

  public static Optional<TrickForms> forms(
      final DynamicRegistryManager registries, final ItemStack stack) {
    return stack.getItem() instanceof TrickWeaponItem
        ? HunterWeapons.of(registries, stack).trick()
        : Optional.empty();
  }

  public static void stamp(final ItemStack stack, final DynamicRegistryManager registries) {
    forms(registries, stack).ifPresent(forms -> stamp(stack, forms));
  }

  static void stamp(final ItemStack stack, final TrickForms forms) {
    if (!forms.equals(stack.get(TrickComponents.STATS))) {
      stack.set(TrickComponents.STATS, forms);
    }
    final TrickForm form = TrickComponents.form(stack);
    final AttributeModifiersComponent stats = FormModifiers.of(forms.of(form), forms.braces(form));
    if (!stats.equals(stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS))) {
      stack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, stats);
    }
  }
}
