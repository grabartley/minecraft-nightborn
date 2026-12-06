package com.grahambartley.nightborn.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.trick.TrickItems;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CenserComponentsTest {

  @ParameterizedTest(name = "stamped {0}, {1} left: burning {2}")
  @CsvSource({"false, 0, false", "true, 0, false", "true, 1, true", "true, 60, true"})
  @DisplayName("a censer is lit only while its stored incense has swings left")
  void burning(final boolean stamped, final int left, final boolean burning) {
    final ItemStack censer = new ItemStack(TrickItems.CENSER_FLAIL);
    if (stamped) {
      censer.set(CenserComponents.INCENSE, new Incense(left, 60));
    }
    assertEquals(burning, CenserComponents.burning(censer));
    assertEquals(stamped ? new Incense(left, 60) : Incense.NONE, CenserComponents.incense(censer));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"true", "false"})
  @DisplayName("an empty hand never burns, whatever it once held")
  void emptyNeverBurns(final boolean stamped) {
    final ItemStack censer = new ItemStack(TrickItems.CENSER_FLAIL);
    if (stamped) {
      censer.set(CenserComponents.INCENSE, Incense.full(60));
    }
    censer.setCount(0);
    assertEquals(false, CenserComponents.burning(censer));
  }
}
