package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.config.GearSettings;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class KnifeStampTest {

  @ParameterizedTest(name = "{0} damage every {1} ticks")
  @CsvSource({"5, 12", "7, 10", "1, 60"})
  @DisplayName("a held knife takes the server's knife damage and blow time")
  void stampsTheKnife(final int damage, final int ticks) {
    final ItemStack knife = new ItemStack(GearItems.HUNTING_KNIFE);
    KnifeStamp.stamp(knife, settings(damage, ticks));
    assertEquals(
        HuntingKnifeItem.modifiers(damage, ticks),
        knife.get(DataComponentTypes.ATTRIBUTE_MODIFIERS));
  }

  @ParameterizedTest(name = "{0} damage every {1} ticks")
  @CsvSource({"7, 10"})
  @DisplayName("any other held item keeps its own modifiers")
  void leavesOtherItemsAlone(final int damage, final int ticks) {
    final ItemStack sword = new ItemStack(Items.IRON_SWORD);
    final var before = sword.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
    KnifeStamp.stamp(sword, settings(damage, ticks));
    assertEquals(before, sword.get(DataComponentTypes.ATTRIBUTE_MODIFIERS));
  }

  private static GearSettings settings(final int damage, final int ticks) {
    return new GearSettings(4, 6, 40, 10, 60, 5, 3, 10, damage, ticks, 5, 12, 120, 30);
  }
}
