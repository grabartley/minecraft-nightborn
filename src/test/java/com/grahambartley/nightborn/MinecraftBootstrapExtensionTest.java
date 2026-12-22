package com.grahambartley.nightborn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MinecraftBootstrapExtensionTest {

  private ClassLoader beforeEachLoader;

  @BeforeEach
  void recordLoader() {
    beforeEachLoader = Thread.currentThread().getContextClassLoader();
  }

  @Test
  @DisplayName("setup runs with the game's class loader as the thread's context loader")
  void beforeEachUsesGameLoader() {
    assertSame(MinecraftBootstrapExtensionTest.class.getClassLoader(), beforeEachLoader);
  }

  @Test
  @DisplayName("a test runs with the game's class loader as the thread's context loader")
  void testUsesGameLoader() {
    assertSame(
        MinecraftBootstrapExtensionTest.class.getClassLoader(),
        Thread.currentThread().getContextClassLoader());
  }

  @ParameterizedTest(name = "split {1} from {0}: {1} taken, {2} left")
  @CsvSource({"1, 1, 0", "16, 4, 12", "64, 63, 1"})
  @DisplayName("a stack splits as it does in game, with every mod's item hooks loaded")
  void splitsLikeInGame(final int count, final int taken, final int left) {
    final ItemStack stack = new ItemStack(Items.BREAD, count);
    assertEquals(taken, stack.split(taken).getCount());
    assertEquals(left, stack.getCount());
  }
}
