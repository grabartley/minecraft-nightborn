package com.grahambartley.nightborn.slayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class QuickShotsTest {

  private static ItemStack crossbow(final boolean charged) {
    final ItemStack crossbow = new ItemStack(Items.CROSSBOW);
    if (charged) {
      crossbow.set(
          DataComponentTypes.CHARGED_PROJECTILES,
          ChargedProjectilesComponent.of(new ItemStack(Items.ARROW)));
    }
    return crossbow;
  }

  private static LivingEntity holding(final Hand hand, final ItemStack stack) {
    final LivingEntity caster = mock(LivingEntity.class);
    for (final Hand each : Hand.values()) {
      when(caster.getStackInHand(each)).thenReturn(each == hand ? stack : ItemStack.EMPTY);
    }
    return caster;
  }

  @ParameterizedTest(name = "{0}, charged {1}: {2}")
  @CsvSource({"crossbow, true, true", "crossbow, false, false", "stick, false, false"})
  @DisplayName("Quick Shot fires a charged crossbow, never an empty one or a stick")
  void ready(final String held, final boolean charged, final boolean ready) {
    final ItemStack stack =
        held.equals("crossbow") ? crossbow(charged) : new ItemStack(Items.STICK);
    assertEquals(ready, QuickShots.ready(holding(Hand.MAIN_HAND, stack), Hand.MAIN_HAND));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Hand.class)
  @DisplayName("Quick Shot finds the loaded weapon in either hand")
  void loaded(final Hand hand) {
    assertEquals(Optional.of(hand), QuickShots.loaded(holding(hand, crossbow(true))));
  }
}
