package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

public final class SilverLimbData {

  public static final RegistryKey<Registry<SilverLimbTerms>> TERMS =
      RegistryKey.ofRegistry(Identifier.of(Nightborn.MOD_ID, "silver_limb"));

  static final Identifier SILVER_LIMB = Identifier.of(Nightborn.MOD_ID, "silver_limb");

  private SilverLimbData() {}

  static void register() {
    DynamicRegistries.register(TERMS, SilverLimbTerms.CODEC);
  }

  public static SilverLimbTerms terms(final DynamicRegistryManager registries) {
    return registries
        .getOptional(TERMS)
        .map(registry -> registry.get(SILVER_LIMB))
        .orElse(SilverLimbTerms.DEFAULT);
  }
}
