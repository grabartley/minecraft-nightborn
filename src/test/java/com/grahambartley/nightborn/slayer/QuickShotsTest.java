package com.grahambartley.nightborn.slayer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.gun.GunState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class QuickShotsTest {

  @ParameterizedTest(name = "{0}, loaded {1}: {2}")
  @CsvSource({
    "pistol, true, true",
    "pistol, false, false",
    "crossbow, false, false",
    "stick, false, false"
  })
  @DisplayName("Quick Shot fires a loaded gun or a charged crossbow, and nothing else")
  void ready(final String held, final boolean loaded, final boolean ready) {
    final ItemStack stack =
        switch (held) {
          case "pistol" -> new ItemStack(GunItems.WHEELLOCK_PISTOL);
          case "crossbow" -> new ItemStack(Items.CROSSBOW);
          default -> new ItemStack(Items.STICK);
        };
    if (loaded) {
      GunComponents.set(
          stack, new GunState(5, new ItemStack(GunItems.IRON_BALL), GunState.STEPS, 0, 0));
    }
    assertEquals(ready, QuickShots.ready(stack));
  }
}
