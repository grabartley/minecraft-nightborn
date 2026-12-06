package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.enchantment.Enchantment;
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
  public static final TagKey<Item> NEVER_PIERCES =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "never_pierces"));
  public static final TagKey<Item> TRICK_WEAPONS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "trick_weapons"));
  public static final TagKey<Enchantment> NEVER_ON_TRICK_WEAPONS =
      TagKey.of(
          RegistryKeys.ENCHANTMENT, Identifier.of(Nightborn.MOD_ID, "never_on_trick_weapons"));

  private EnchantGuard() {}

  static void register() {
    EnchantmentEvents.ALLOW_ENCHANTING.register(
        (enchantment, target, context) ->
            refusesSweep(
                        enchantment.matchesKey(Enchantments.SWEEPING_EDGE),
                        target.isIn(NEVER_SWEEPS))
                    || refusesMultishot(
                        enchantment.matchesKey(Enchantments.MULTISHOT), target.isIn(SINGLE_SHOT))
                    || refusesPiercing(
                        enchantment.matchesKey(Enchantments.PIERCING), target.isIn(NEVER_PIERCES))
                    || refusesOnTrick(
                        enchantment.isIn(NEVER_ON_TRICK_WEAPONS), target.isIn(TRICK_WEAPONS))
                ? TriState.FALSE
                : TriState.DEFAULT);
  }

  static boolean refusesSweep(final boolean sweepingEdge, final boolean neverSweeps) {
    return sweepingEdge && neverSweeps;
  }

  static boolean refusesOnTrick(final boolean refused, final boolean trick) {
    return refused && trick;
  }

  static boolean refusesPiercing(final boolean piercing, final boolean neverPierces) {
    return piercing && neverPierces;
  }

  static boolean refusesMultishot(final boolean multishot, final boolean singleShot) {
    return multishot && singleShot;
  }
}
