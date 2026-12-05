package com.grahambartley.nightborn.gun;

import net.minecraft.item.ItemStack;

public final class Drowning {

  private Drowning() {}

  public static boolean loses(final boolean loaded, final boolean submerged) {
    return loaded && submerged;
  }

  public static void soak(final ItemStack gun, final boolean submerged) {
    final GunState state = GunComponents.state(gun);
    if (loses(state.loaded(), submerged)) {
      GunComponents.set(gun, state.drowned());
    }
  }
}
