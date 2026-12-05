package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.UseAction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PistolItemTest {

  @ParameterizedTest(name = "steps {0}, ball {1}: {2}")
  @CsvSource({"3, true, true", "3, false, false", "2, true, false", "0, false, false"})
  @DisplayName("a pistol reads as loaded only with a rammed ball")
  void loaded(final int steps, final boolean ball, final boolean loaded) {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    GunComponents.set(
        gun,
        new GunState(5, ball ? new ItemStack(GunItems.IRON_BALL) : ItemStack.EMPTY, steps, 0, 0));
    assertEquals(loaded, PistolItem.loaded(gun));
  }

  @Test
  @DisplayName("nothing but a pistol reads as a loaded pistol")
  void onlyPistols() {
    final ItemStack crossbow = new ItemStack(Items.CROSSBOW);
    GunComponents.set(
        crossbow, new GunState(5, new ItemStack(GunItems.IRON_BALL), GunState.STEPS, 0, 0));
    assertEquals(false, PistolItem.loaded(crossbow));
  }

  static Stream<Arguments> repairs() {
    return Stream.of(
        Arguments.of(Items.IRON_INGOT, true),
        Arguments.of(Items.IRON_NUGGET, false),
        Arguments.of(Items.GOLD_INGOT, false));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("repairs")
  @DisplayName("a pistol is mended with iron ingots")
  void repairs(final Item ingredient, final boolean repairs) {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    assertEquals(repairs, GunItems.WHEELLOCK_PISTOL.canRepair(gun, new ItemStack(ingredient)));
  }

  @Test
  @DisplayName("holding use reloads with no vanilla pose, for as long as it is held")
  void use() {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    final PistolItem pistol = (PistolItem) GunItems.WHEELLOCK_PISTOL;
    assertEquals(UseAction.NONE, pistol.getUseAction(gun));
    assertEquals(PistolItem.USE_TICKS, pistol.getMaxUseTime(gun, null));
    assertEquals(200, PistolItem.DURABILITY);
  }
}
