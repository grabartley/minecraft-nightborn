package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.censer.Incense;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickWeaponItemTest {

  static Stream<Arguments> grades() {
    return Stream.of(
        Arguments.of(TrickItems.SAW_BLADE, "saw_blade", 250),
        Arguments.of(TrickItems.SILVER_SAW_BLADE, "saw_blade", 180),
        Arguments.of(TrickItems.ASHEN_SILVER_SAW_BLADE, "saw_blade", 500),
        Arguments.of(TrickItems.SILVER_CHAIN, "silver_chain", 180),
        Arguments.of(TrickItems.ASHEN_SILVER_CHAIN, "silver_chain", 500),
        Arguments.of(TrickItems.BOAR_SPEAR, "boar_spear", 250),
        Arguments.of(TrickItems.SILVER_BOAR_SPEAR, "boar_spear", 180),
        Arguments.of(TrickItems.ASHEN_SILVER_BOAR_SPEAR, "boar_spear", 500),
        Arguments.of(TrickItems.CENSER_FLAIL, "censer_flail", 250),
        Arguments.of(TrickItems.SILVER_CENSER_FLAIL, "censer_flail", 180),
        Arguments.of(TrickItems.ASHEN_SILVER_CENSER_FLAIL, "censer_flail", 500));
  }

  @ParameterizedTest(name = "{0}: {1}, {2} durability")
  @MethodSource("grades")
  @DisplayName("every grade draws the one model its weapon shares, and wears at its own rate")
  void grade(final Item item, final String model, final int durability) {
    assertEquals(model, ((TrickWeaponItem) item).model());
    assertEquals(durability, new ItemStack(item).getMaxDamage());
  }

  @ParameterizedTest(name = "{0}, {1} swings left: lit {2}")
  @CsvSource({"saw_blade, 60, false", "censer_flail, 60, true", "censer_flail, 0, false"})
  @DisplayName("only a censer with incense left draws lit")
  void lit(final String weapon, final int left, final boolean lit) {
    final ItemStack stack =
        new ItemStack("saw_blade".equals(weapon) ? TrickItems.SAW_BLADE : TrickItems.CENSER_FLAIL);
    stack.set(CenserComponents.INCENSE, new Incense(left, 60));
    assertEquals(lit, ((TrickWeaponItem) stack.getItem()).lit(stack));
  }
}
