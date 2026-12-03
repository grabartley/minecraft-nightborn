package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.OptionalInt;
import net.minecraft.item.ItemStack;

public final class Spares {

  private Spares() {}

  public static OptionalInt next(final List<ItemStack> slots, final int selected) {
    for (int slot = 0; slot < slots.size(); slot++) {
      if (slot != selected && !slots.get(slot).isEmpty()) {
        return OptionalInt.of(slot);
      }
    }
    return OptionalInt.empty();
  }
}
