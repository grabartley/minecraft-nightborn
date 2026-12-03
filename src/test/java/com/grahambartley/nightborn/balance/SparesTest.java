package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SparesTest {

  @ParameterizedTest(name = "slots {0} with {1} selected draw slot {2}")
  @CsvSource({
    "'- x x', 0, 1",
    "'x - x', 0, 2",
    "'x x', 0, 1",
    "'- - -', 0, -1",
    "'x', 0, -1",
    "'', 0, -1"
  })
  void next(final String slots, final int selected, final int want) {
    final List<ItemStack> stacks = new ArrayList<>();
    for (final String slot : slots.isBlank() ? new String[0] : slots.split(" ")) {
      stacks.add(slot.equals("x") ? new ItemStack(Items.STICK) : ItemStack.EMPTY);
    }
    assertEquals(want, Spares.next(stacks, selected).orElse(-1));
  }
}
