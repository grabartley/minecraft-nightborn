package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.dismember.LimbKind;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GuildLimbOrderTest {

  @ParameterizedTest(name = "{0} at {1} emeralds")
  @CsvSource({"ARM, 24, arm", "LEG, 40, leg", "ARM, 0, arm"})
  @DisplayName("each fitting names its limb and the price the visitor pays")
  void label(final LimbKind kind, final int price, final String key) {
    final TranslatableTextContent label =
        (TranslatableTextContent) GuildLimbOrder.label(kind, price).getContent();
    assertEquals("nightborn.guild.silver_limb." + key, label.getKey());
    assertArrayEquals(new Object[] {price}, label.getArgs());
  }

  @Test
  @DisplayName("the fitting has its own action and the silver limb icon")
  void ids() {
    assertEquals(Identifier.of("nightborn", "guild_silver_limb"), new GuildLimbOrder().id());
    assertEquals(Identifier.of("nightborn", "wheel/silver_limb"), GuildLimbOrder.ICON);
  }

  @ParameterizedTest(name = "fittable {0}, holding {1} for {2}: {3}")
  @CsvSource({
    "true, 24, 24, FIT",
    "true, 50, 40, FIT",
    "true, 30, 40, TOO_POOR",
    "true, 0, 0, FIT",
    "false, 50, 24, NONE",
    "false, 0, 24, NONE"
  })
  @DisplayName("the Master fits only a limb that can take silver, and only for one who can pay")
  void outcome(
      final boolean fittable,
      final int held,
      final int price,
      final GuildLimbOrder.Outcome expected) {
    assertEquals(expected, GuildLimbOrder.outcome(fittable, held, price));
  }
}
