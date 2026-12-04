package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class SweepGuard {

  public static final TagKey<Item> NEVER_SWEEPS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "never_sweeps"));

  private SweepGuard() {}

  static void register() {
    EnchantmentEvents.ALLOW_ENCHANTING.register(
        (enchantment, target, context) ->
            refuses(enchantment.matchesKey(Enchantments.SWEEPING_EDGE), target.isIn(NEVER_SWEEPS))
                ? TriState.FALSE
                : TriState.DEFAULT);
  }

  static boolean refuses(final boolean sweepingEdge, final boolean neverSweeps) {
    return sweepingEdge && neverSweeps;
  }
}
