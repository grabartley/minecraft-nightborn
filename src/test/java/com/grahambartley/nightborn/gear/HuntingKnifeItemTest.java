package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.config.GearSettings;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HuntingKnifeItemTest {

  @ParameterizedTest(name = "{0} damage every {1} ticks: +{2} damage, {3} speed")
  @CsvSource({"5, 12, 4.0, -2.3333", "7, 10, 6.0, -2.0", "1, 20, 0.0, -3.0"})
  @DisplayName("the knife's held modifiers follow its damage and blow time")
  void modifiers(final int damage, final int ticks, final double plus, final double speed) {
    final AttributeModifiersComponent modifiers = HuntingKnifeItem.modifiers(damage, ticks);
    assertEquals(plus, value(modifiers, true), 1.0E-4);
    assertEquals(speed, value(modifiers, false), 1.0E-4);
  }

  @ParameterizedTest(name = "defaults {0} and {1}")
  @CsvSource({"5, 12"})
  @DisplayName("the knife's defaults are its settings' defaults: 5 damage, one blow every 12 ticks")
  void defaultsFromSettings(final int damage, final int ticks) {
    assertEquals(damage, GearSettings.HUNTING_KNIFE_DAMAGE.defaultValue());
    assertEquals(ticks, GearSettings.HUNTING_KNIFE_BLOW_TICKS.defaultValue());
  }

  private static double value(final AttributeModifiersComponent modifiers, final boolean damage) {
    return modifiers.modifiers().stream()
        .filter(
            entry ->
                entry
                    .attribute()
                    .equals(
                        damage
                            ? EntityAttributes.GENERIC_ATTACK_DAMAGE
                            : EntityAttributes.GENERIC_ATTACK_SPEED))
        .mapToDouble(entry -> entry.modifier().value())
        .sum();
  }
}
