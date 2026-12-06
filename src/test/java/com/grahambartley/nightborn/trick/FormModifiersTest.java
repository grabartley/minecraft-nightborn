package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class FormModifiersTest {

  static Map<RegistryEntry<EntityAttribute>, Double> sums(final AttributeModifiersComponent mods) {
    final Map<RegistryEntry<EntityAttribute>, Double> sums = new HashMap<>();
    mods.modifiers()
        .forEach(entry -> sums.merge(entry.attribute(), entry.modifier().value(), Double::sum));
    return sums;
  }

  @ParameterizedTest(name = "{0} damage, {1} ticks, {2} reach")
  @CsvSource({"5, 12, 0.0, 4.0, -2.3333, 0.0", "7, 20, 1.5, 6.0, -3.0, 1.5"})
  @DisplayName("a form's damage, pace and reach become the hand's attributes")
  void modifiers(
      final float damage,
      final int ticks,
      final double reach,
      final double damageMod,
      final double speedMod,
      final double reachMod) {
    final AttributeModifiersComponent mods =
        FormModifiers.of(
            new FormStats(damage, 2.0F, ticks, reach, false, 3.0, new ChangeStrike(6.0F, 0.0)));
    final Map<RegistryEntry<EntityAttribute>, Double> sums = sums(mods);
    assertEquals(damageMod, sums.get(EntityAttributes.GENERIC_ATTACK_DAMAGE), 1.0E-4);
    assertEquals(speedMod, sums.get(EntityAttributes.GENERIC_ATTACK_SPEED), 1.0E-4);
    assertEquals(
        reachMod, sums.getOrDefault(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, 0.0), 1.0E-9);
    assertFalse(mods.showInTooltip());
  }

  @ParameterizedTest(name = "braced {0}")
  @CsvSource({"true, -0.4, -0.1", "false, 0.0, 0.0"})
  @DisplayName("a braced form slows the holder and keeps its jump to one block")
  void brace(final boolean braced, final double speedMod, final double jumpMod) {
    final TrickBrace brace =
        new TrickBrace(
            0.6,
            0.9,
            90.0F,
            2.5,
            10,
            6.0F,
            40,
            80,
            Identifier.of("nightborn", "item.boar_spear.stop"));
    final Map<RegistryEntry<EntityAttribute>, Double> sums =
        sums(
            FormModifiers.of(
                new FormStats(6.0F, 2.0F, 22, 2.5, false, 3.0, new ChangeStrike(7.0F, 2.5)),
                braced ? Optional.of(brace) : Optional.empty()));
    assertEquals(speedMod, sums.getOrDefault(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0), 1.0E-9);
    assertEquals(jumpMod, sums.getOrDefault(EntityAttributes.GENERIC_JUMP_STRENGTH, 0.0), 1.0E-9);
    assertEquals(2.5, sums.get(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE), 1.0E-9);
  }
}
