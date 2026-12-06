package com.grahambartley.nightborn.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.trick.TrickItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class IncenseRefillTest {

  @ParameterizedTest(name = "{0} with {1} swings left, fed {2}: takes {3}")
  @CsvSource({
    "censer_flail, 0, charcoal, true",
    "silver_censer_flail, 0, charcoal, true",
    "censer_flail, 1, charcoal, false",
    "censer_flail, 60, charcoal, false",
    "censer_flail, 0, coal, false",
    "saw_blade, 0, charcoal, false"
  })
  @DisplayName("charcoal is taken only by a spent censer, so no charge is ever wasted")
  void takes(final String weapon, final int left, final String fuel, final boolean takes) {
    final Item item =
        switch (weapon) {
          case "censer_flail" -> TrickItems.CENSER_FLAIL;
          case "silver_censer_flail" -> TrickItems.SILVER_CENSER_FLAIL;
          default -> TrickItems.SAW_BLADE;
        };
    final ItemStack censer = new ItemStack(item);
    censer.set(CenserComponents.INCENSE, new Incense(left, 60));
    final ItemStack fed = new ItemStack("charcoal".equals(fuel) ? Items.CHARCOAL : Items.COAL);
    assertEquals(takes, IncenseRefill.takes(censer, fed));
  }
}
