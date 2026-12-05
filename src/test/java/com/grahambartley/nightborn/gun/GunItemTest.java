package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.UseAction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunItemTest {

  @ParameterizedTest(name = "steps {0}, ball {1}: {2}")
  @CsvSource({"3, true, true", "3, false, false", "2, true, false", "0, false, false"})
  @DisplayName("a gun reads as loaded only with a rammed ball")
  void loaded(final int steps, final boolean ball, final boolean loaded) {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    GunComponents.set(
        gun,
        new GunState(5, ball ? new ItemStack(GunItems.IRON_BALL) : ItemStack.EMPTY, steps, 0, 0));
    assertEquals(loaded, GunItem.loaded(gun));
  }

  @Test
  @DisplayName("nothing but a gun reads as a loaded gun")
  void onlyPistols() {
    final ItemStack crossbow = new ItemStack(Items.CROSSBOW);
    GunComponents.set(
        crossbow, new GunState(5, new ItemStack(GunItems.IRON_BALL), GunState.STEPS, 0, 0));
    assertEquals(false, GunItem.loaded(crossbow));
  }

  @Test
  @DisplayName("holding use reloads with no vanilla pose, for as long as it is held")
  void use() {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    final PistolItem pistol = (PistolItem) GunItems.WHEELLOCK_PISTOL;
    assertEquals(UseAction.NONE, pistol.getUseAction(gun));
    assertEquals(GunItem.USE_TICKS, pistol.getMaxUseTime(gun, null));
  }
}
