package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gun.GunSupply;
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
  public boolean hasRound(final Predicate<ItemStack> fits) {
    return belt.rounds() > 0 && stack().filter(fits).isPresent();
  }

  @Override
  public Optional<ItemStack> takeRound(final Predicate<ItemStack> fits) {
    final Optional<ItemStack> next = stack().filter(fits);
    return next.isPresent() && belt.takeRound() ? next : Optional.empty();
  }

  @Override
  public boolean hasGunpowder() {
    return false;
  }

  @Override
  public boolean takeGunpowder() {
    return false;
  }

  private Optional<ItemStack> stack() {
    return round.flatMap(GuildData::item).map(ItemStack::new);
  }
}
