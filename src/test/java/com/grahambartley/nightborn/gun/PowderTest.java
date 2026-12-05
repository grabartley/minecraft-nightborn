package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PowderTest {

  @ParameterizedTest(name = "powder {0}, steps {1}: {2}")
  @CsvSource({"0, 0, true", "0, 2, true", "1, 0, false", "20, 3, false"})
  @DisplayName("a gun takes more powder only once its charge is spent")
  void takes(final int powder, final int steps, final boolean takes) {
    assertEquals(takes, Powder.takes(new GunState(powder, ItemStack.EMPTY, steps, 0, 0)));
  }
}
