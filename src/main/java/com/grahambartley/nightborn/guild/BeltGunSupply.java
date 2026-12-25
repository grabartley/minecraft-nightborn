package com.grahambartley.nightborn.guild;

import com.grahambartley.shared.guns.api.GunSupply;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public final class BeltGunSupply implements GunSupply {

  private final KitBelt belt;
  private final Optional<Identifier> round;

  public BeltGunSupply(final KitBelt belt, final Optional<Identifier> round) {
    this.belt = belt;
    this.round = round;
  }

  @Override
  public boolean has(final Predicate<ItemStack> wanted) {
    return belt.rounds() > 0 && stack().filter(wanted).isPresent();
  }

  @Override
  public Optional<ItemStack> take(final Predicate<ItemStack> wanted) {
    return stack().filter(wanted).filter(next -> belt.takeRound());
  }

  @Override
  public void give(final ItemStack stack) {}

  private Optional<ItemStack> stack() {
    return round.flatMap(GuildData::item).map(ItemStack::new);
  }
}
