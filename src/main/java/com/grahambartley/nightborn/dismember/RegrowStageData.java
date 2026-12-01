package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

public final class RegrowStageData {

  public static final RegistryKey<Registry<RegrowStages>> STAGES =
      RegistryKey.ofRegistry(Identifier.of(Nightborn.MOD_ID, "regrow_stages"));

  static final Identifier HUMANOID = Identifier.of(Nightborn.MOD_ID, "humanoid");

  private RegrowStageData() {}

  static void register() {
    DynamicRegistries.registerSynced(STAGES, RegrowStages.CODEC);
  }

  public static RegrowStages stages(final DynamicRegistryManager registries) {
    return registries
        .getOptional(STAGES)
        .map(registry -> registry.get(HUMANOID))
        .orElse(RegrowStages.DEFAULT);
  }
}
