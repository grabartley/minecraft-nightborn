package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.OptionalInt;
import net.minecraft.util.Identifier;

public final class Finishers {

  private Finishers() {}

  public static OptionalInt slot(
      final List<Identifier> slots, final int selected, final Identifier wanted) {
    if (selected >= 0 && selected < slots.size() && wanted.equals(slots.get(selected))) {
      return OptionalInt.empty();
    }
    for (int slot = 0; slot < slots.size(); slot++) {
      if (slot != selected && wanted.equals(slots.get(slot))) {
        return OptionalInt.of(slot);
      }
    }
    return OptionalInt.empty();
  }
}
