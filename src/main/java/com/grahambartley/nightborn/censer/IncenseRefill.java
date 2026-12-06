package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.gear.HunterWeapons;
import com.grahambartley.nightborn.gear.SmokeRule;
import com.grahambartley.nightborn.sound.NightbornSounds;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class IncenseRefill {

  private IncenseRefill() {}

  public static boolean takes(final ItemStack censer, final ItemStack fuel) {
    return censer.getItem() instanceof CenserFlailItem
        && fuel.isOf(Items.CHARCOAL)
        && CenserComponents.incense(censer).takesCharcoal();
  }

  public static boolean fill(
      final PlayerEntity player, final ItemStack censer, final ItemStack charcoal) {
    if (!takes(censer, charcoal)) {
      return false;
    }
    final Optional<Integer> full = full(player, censer);
    if (full.isEmpty()) {
      return false;
    }
    censer.set(CenserComponents.INCENSE, Incense.full(full.get()));
    charcoal.decrementUnlessCreative(1, player);
    player.playSound(NightbornSounds.CENSER_FLAIL_KINDLE, 1.0F, 1.0F);
    return true;
  }

  static Optional<Integer> full(final PlayerEntity player, final ItemStack censer) {
    final int stamped = CenserComponents.incense(censer).full();
    if (stamped > 0) {
      return Optional.of(stamped);
    }
    return HunterWeapons.of(player.getRegistryManager(), censer)
        .smoke()
        .map(SmokeRule::incenseSwings);
  }
}
