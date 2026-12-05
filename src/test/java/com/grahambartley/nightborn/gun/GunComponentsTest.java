package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunComponentsTest {

  @Test
  @DisplayName("a gun with no state yet is empty")
  void emptyByDefault() {
    assertEquals(GunState.EMPTY, GunComponents.state(new ItemStack(GunItems.WHEELLOCK_PISTOL)));
    assertEquals(GunState.EMPTY, GunComponents.state(new ItemStack(Items.CROSSBOW)));
  }

  @ParameterizedTest(name = "powder {0}, steps {1}, fouling {2}")
  @CsvSource({"20, 3, 0", "0, 1, 12", "7, 0, 30"})
  @DisplayName("the state stays on the item and goes with a copy of it")
  void storedOnItem(final int powder, final int steps, final int fouling) {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    final GunState state =
        new GunState(powder, new ItemStack(GunItems.IRON_BALL), steps, fouling, 0);
    GunComponents.set(gun, state);
    assertEquals(state, GunComponents.state(gun));
    assertEquals(state, GunComponents.state(gun.copy()));
  }
}
