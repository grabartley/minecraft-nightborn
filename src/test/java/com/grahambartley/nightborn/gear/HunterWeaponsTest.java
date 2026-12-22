package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.Map;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HunterWeaponsTest {

  private static final Map<Identifier, HunterWeapon> DATA =
      Map.of(Identifier.of("minecraft", "iron_sword"), new HunterWeapon(3.0, 1.0F));

  @ParameterizedTest(name = "{0}: x{1}")
  @CsvSource({"sword, 3.0", "stick, 1.0", "empty, 1.0"})
  @DisplayName("an item with data reads it, and an empty hand or an item without data is plain")
  void readsTheWeaponsData(final String held, final double multiplier) {
    final ItemStack stack =
        switch (held) {
          case "sword" -> new ItemStack(Items.IRON_SWORD);
          case "stick" -> new ItemStack(Items.STICK);
          default -> ItemStack.EMPTY;
        };
    assertEquals(multiplier, HunterWeapons.of(DATA::get, stack).windowMultiplier());
  }
}
