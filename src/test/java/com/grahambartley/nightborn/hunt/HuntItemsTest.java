package com.grahambartley.nightborn.hunt;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.testing.ShippedRecipes;
import java.io.IOException;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class HuntItemsTest {

  @Test
  @DisplayName(
      "a bell ringed by four guild master's seals makes the hunter's bell, and three do not")
  void bellNeedsFourSeals() throws IOException {
    final ItemStack made = bell(HuntItems.GUILD_MASTERS_SEAL);
    assertTrue(ItemStack.areEqual(new ItemStack(HuntItems.HUNTERS_BELL), made));
    assertTrue(bell(Items.AIR).isEmpty());
  }

  private static ItemStack bell(final Item lastSeal) throws IOException {
    final Item seal = HuntItems.GUILD_MASTERS_SEAL;
    return ShippedRecipes.craft(
        "hunters_bell",
        Items.AIR,
        seal,
        Items.AIR,
        seal,
        Items.BELL,
        seal,
        Items.AIR,
        lastSeal,
        Items.AIR);
  }
}
