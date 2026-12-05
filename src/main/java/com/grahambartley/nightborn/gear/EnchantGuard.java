package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class EnchantGuard {

  public static final TagKey<Item> NEVER_SWEEPS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "never_sweeps"));
  public static final TagKey<Item> SINGLE_SHOT =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "single_shot"));

  private EnchantGuard() {}

  static void register() {
    EnchantmentEvents.ALLOW_ENCHANTING.register(
        (enchantment, target, context) ->
            refusesSweep(
                        enchantment.matchesKey(Enchantments.SWEEPING_EDGE),
                        target.isIn(NEVER_SWEEPS))
                    || refusesMultishot(
                        enchantment.matchesKey(Enchantments.MULTISHOT), target.isIn(SINGLE_SHOT))
                ? TriState.FALSE
                : TriState.DEFAULT);
  }

  static boolean refusesSweep(final boolean sweepingEdge, final boolean neverSweeps) {
    return sweepingEdge && neverSweeps;
  }

  static boolean refusesMultishot(final boolean multishot, final boolean singleShot) {
    return multishot && singleShot;
  }
}
