package com.grahambartley.nightborn.mirror;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.testing.ShippedRecipes;
import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class MirrorItemsTest {

  @Test
  @DisplayName("glass and a gold ingot make a hand mirror")
  void handMirrorRecipe() throws IOException {
    final ItemStack mirror = new ItemStack(MirrorItems.HAND_MIRROR);
    final ItemStack made =
        ShippedRecipes.craft(
            "hand_mirror",
            Items.GLASS,
            Items.GOLD_INGOT,
            Items.AIR,
            Items.AIR,
            Items.AIR,
            Items.AIR,
            Items.AIR,
            Items.AIR,
            Items.AIR);
    assertTrue(ItemStack.areEqual(mirror, made));
  }
}
