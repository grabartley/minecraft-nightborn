package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.sound.NightbornSounds;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class Powder {

  private Powder() {}

  public static boolean takes(final GunState state) {
    return state.dry();
  }

  public static boolean fill(
      final PlayerEntity player, final ItemStack gun, final ItemStack powder) {
    final GunState state = GunComponents.state(gun);
    if (!takes(state) || powder.isEmpty()) {
      return false;
    }
    final Optional<GunProfile> profile = GunItem.profile(gun);
    if (profile.isEmpty()) {
      return false;
    }
    GunComponents.set(gun, state.filled(profile.get().shotsPerPowder()));
    powder.decrementUnlessCreative(1, player);
    player.playSound(NightbornSounds.GUN_POWDER, 1.0F, 1.0F);
    return true;
  }
}
