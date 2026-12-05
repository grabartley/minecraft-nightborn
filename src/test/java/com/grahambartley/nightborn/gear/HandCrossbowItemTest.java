package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HandCrossbowItemTest {

  static Stream<Arguments> ammo() {
    return Stream.of(
        Arguments.of(Items.ARROW, true),
        Arguments.of(Items.TIPPED_ARROW, true),
        Arguments.of(Items.SPECTRAL_ARROW, true),
        Arguments.of(Items.FIREWORK_ROCKET, false),
        Arguments.of(Items.STICK, false));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("ammo")
  @DisplayName("a hand crossbow takes arrows and bolts but never a firework")
  void takesBoltsAndArrows(final Item item, final boolean takes) {
    assertEquals(takes, HandCrossbowItem.BOLTS.test(new ItemStack(item)));
  }
}
