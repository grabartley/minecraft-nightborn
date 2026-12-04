package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BareHandTest {

  @ParameterizedTest(name = "hotbar {0} with {1} selected picks slot {2}")
  @CsvSource({
    "'- x x', 0, 0",
    "'x - x', 0, 1",
    "'x x -', 0, 2",
    "'x - -', 2, 2",
    "'x x x', 1, -1",
    "'', 0, -1"
  })
  @DisplayName("a player-like vampire fights from an empty hotbar slot, keeping the one it holds")
  void emptySlot(final String slots, final int selected, final int want) {
    final List<ItemStack> hotbar = new ArrayList<>();
    for (final String slot : slots.isBlank() ? new String[0] : slots.split(" ")) {
      hotbar.add(slot.equals("x") ? new ItemStack(Items.BOOK) : ItemStack.EMPTY);
    }
    assertEquals(want, BareHand.emptySlot(hotbar, selected).orElse(-1));
  }
}
