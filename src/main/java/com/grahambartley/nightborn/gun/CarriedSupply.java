package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.accessory.Accessories;
import com.grahambartley.nightborn.accessory.AccessoryStore;
import com.grahambartley.nightborn.accessory.WornStores;
import com.grahambartley.nightborn.faction.Faction;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class CarriedSupply implements GunSupply {

  private static final Predicate<ItemStack> GUNPOWDER = stack -> stack.isOf(Items.GUNPOWDER);

  private final PlayerEntity player;

  public CarriedSupply(final PlayerEntity player) {
    this.player = player;
  }

  @Override
  public boolean hasRound(final Predicate<ItemStack> fits) {
    return player.isInCreativeMode() || find(fits);
  }

  @Override
  public Optional<ItemStack> takeRound(final Predicate<ItemStack> fits) {
    final Optional<ItemStack> taken = take(fits);
    if (taken.isEmpty() && player.isInCreativeMode()) {
      return Stream.of(GunItems.IRON_BALL, GunItems.IRON_SHOT)
          .map(ItemStack::new)
          .filter(fits)
          .findFirst();
    }
    return taken;
  }

  @Override
  public boolean hasGunpowder() {
    return player.isInCreativeMode() || find(GUNPOWDER);
  }

  @Override
  public boolean takeGunpowder() {
    return take(GUNPOWDER).isPresent() || player.isInCreativeMode();
  }

  private boolean find(final Predicate<ItemStack> wanted) {
    for (final ItemStack store : stores()) {
      if (AccessoryStore.contents(store).stream().anyMatch(wanted)) {
        return true;
      }
    }
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      if (wanted.test(inventory.getStack(slot))) {
        return true;
      }
    }
    return false;
  }

  private Optional<ItemStack> take(final Predicate<ItemStack> wanted) {
    if (player.isInCreativeMode()) {
      return peek(wanted);
    }
    for (final ItemStack store : stores()) {
      final Optional<ItemStack> taken = AccessoryStore.takeOne(store, wanted);
      if (taken.isPresent()) {
        return taken;
      }
    }
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      final ItemStack stack = inventory.getStack(slot);
      if (wanted.test(stack)) {
        return Optional.of(stack.split(1));
      }
    }
    return Optional.empty();
  }

  private Optional<ItemStack> peek(final Predicate<ItemStack> wanted) {
    for (final ItemStack store : stores()) {
      final Optional<ItemStack> held =
          AccessoryStore.contents(store).stream().filter(wanted).findFirst();
      if (held.isPresent()) {
        return Optional.of(held.get().copyWithCount(1));
      }
    }
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      final ItemStack stack = inventory.getStack(slot);
      if (wanted.test(stack)) {
        return Optional.of(stack.copyWithCount(1));
      }
    }
    return Optional.empty();
  }

  private List<ItemStack> stores() {
    final List<ItemStack> stores = new ArrayList<>();
    final Faction faction = Vampires.isVampire(player) ? Faction.VAMPIRE : Faction.HUMAN;
    WornStores.worn(player).forEach(worn -> stores.add(worn.stack()));
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      final ItemStack stack = inventory.getStack(slot);
      if (Accessories.of(player.getWorld().getRegistryManager(), stack)
          .filter(accessory -> WornStores.carries(accessory, faction))
          .isPresent()) {
        stores.add(stack);
      }
    }
    return stores;
  }
}
