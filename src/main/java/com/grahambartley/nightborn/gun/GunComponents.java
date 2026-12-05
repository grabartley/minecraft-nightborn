package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.component.ComponentType;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class GunComponents {

  public static final ComponentType<GunState> STATE =
      Registry.register(
          Registries.DATA_COMPONENT_TYPE,
          Identifier.of(Nightborn.MOD_ID, "gun"),
          ComponentType.<GunState>builder()
              .codec(GunState.CODEC)
              .packetCodec(GunState.PACKET_CODEC)
              .build());

  private GunComponents() {}

  public static void register() {}

  public static GunState state(final ItemStack gun) {
    return gun.getOrDefault(STATE, GunState.EMPTY);
  }

  public static void set(final ItemStack gun, final GunState state) {
    gun.set(STATE, state);
  }
}
