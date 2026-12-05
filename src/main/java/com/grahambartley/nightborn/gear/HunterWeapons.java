package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.trick.TrickComponents;
import java.util.function.Function;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

public final class HunterWeapons {

  public static final RegistryKey<Registry<HunterWeapon>> KEY =
      RegistryKey.ofRegistry(Identifier.of(Nightborn.MOD_ID, "hunter_weapon"));

  private HunterWeapons() {}

  static void register() {
    DynamicRegistries.register(KEY, HunterWeapon.CODEC);
  }

  public static HunterWeapon of(final DynamicRegistryManager registries, final ItemStack stack) {
    return of(
        id -> registries.getOptional(KEY).map(registry -> registry.get(id)).orElse(null), stack);
  }

  public static HunterWeapon of(
      final Function<Identifier, HunterWeapon> lookup, final ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return HunterWeapon.PLAIN;
    }
    final HunterWeapon found = lookup.apply(Registries.ITEM.getId(stack.getItem()));
    return found == null ? HunterWeapon.PLAIN : found.in(TrickComponents.form(stack));
  }
}
