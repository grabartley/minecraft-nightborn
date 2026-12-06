package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunItemsTest {

  static Stream<Arguments> items() {
    return Stream.of(
        Arguments.of("wheellock_pistol", GunItems.WHEELLOCK_PISTOL, 1, 200),
        Arguments.of("iron_ball", GunItems.IRON_BALL, 64, 0),
        Arguments.of("silver_ball", GunItems.SILVER_BALL, 64, 0),
        Arguments.of("gunlock", GunItems.GUNLOCK, 64, 0),
        Arguments.of("pistol_barrel", GunItems.PISTOL_BARREL, 64, 0),
        Arguments.of("cleaning_kit", GunItems.CLEANING_KIT, 1, 32),
        Arguments.of("musketoon", GunItems.MUSKETOON, 1, 160),
        Arguments.of("iron_shot", GunItems.IRON_SHOT, 64, 0),
        Arguments.of("silver_shot", GunItems.SILVER_SHOT, 64, 0),
        Arguments.of("musketoon_barrel", GunItems.MUSKETOON_BARREL, 64, 0),
        Arguments.of("musketoon_pattern", GunItems.MUSKETOON_PATTERN, 64, 0));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("items")
  @DisplayName("each gun item is registered under its id with its stack size and durability")
  void registered(final String id, final Item item, final int stack, final int durability) {
    assertSame(item, Registries.ITEM.get(Identifier.of("nightborn", id)));
    final ItemStack held = new ItemStack(item);
    assertEquals(stack, held.getMaxCount());
    assertEquals(durability, held.getMaxDamage());
  }
}
