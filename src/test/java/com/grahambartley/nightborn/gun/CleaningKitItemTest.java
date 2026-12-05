package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CleaningKitItemTest {

  @ParameterizedTest(name = "fouling {0}: {1}")
  @CsvSource({"0, false", "1, true", "30, true"})
  @DisplayName("a kit is only used on a gun with fouling to clear")
  void cleans(final int fouling, final boolean cleans) {
    assertEquals(cleans, CleaningKitItem.cleans(new GunState(3, ItemStack.EMPTY, 0, fouling, 0)));
  }

  @ParameterizedTest(name = "{0} of {1} ticks: {2}")
  @CsvSource({"0, 60, false", "59, 60, false", "60, 60, true", "61, 60, true", "1, 1, true"})
  @DisplayName("cleaning finishes once the cleaning time has passed")
  void done(final int used, final int cleaning, final boolean done) {
    assertEquals(done, CleaningKitItem.done(used, cleaning));
  }

  @Test
  @DisplayName("a kit has 32 uses")
  void uses() {
    assertEquals(CleaningKitItem.USES, new ItemStack(GunItems.CLEANING_KIT).getMaxDamage());
    assertEquals(32, CleaningKitItem.USES);
  }
}
