package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

public final class LimbCostData {

  public static final RegistryKey<Registry<LimbCosts>> COSTS =
      RegistryKey.ofRegistry(Identifier.of(Nightborn.MOD_ID, "limb_costs"));

  static final Identifier HUMANOID = Identifier.of(Nightborn.MOD_ID, "humanoid");

  private LimbCostData() {}

  static void register() {
    DynamicRegistries.registerSynced(COSTS, LimbCosts.CODEC);
  }

  public static LimbCosts costs(final DynamicRegistryManager registries) {
    return registries
        .getOptional(COSTS)
        .map(registry -> registry.get(HUMANOID))
        .orElse(LimbCosts.DEFAULT);
  }
}
