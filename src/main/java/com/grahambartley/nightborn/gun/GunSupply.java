package com.grahambartley.nightborn.gun;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.item.ItemStack;

public interface GunSupply {

  boolean hasRound(Predicate<ItemStack> fits);

  Optional<ItemStack> takeRound(Predicate<ItemStack> fits);

  boolean hasGunpowder();

  boolean takeGunpowder();
}
