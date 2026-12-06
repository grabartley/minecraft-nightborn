package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KitRareTest {

  static final KitRare SAW =
      new KitRare(
          Identifier.of("nightborn", "saw_blade"),
          0.5F,
          List.of(Identifier.of("nightborn", "veteran"), Identifier.of("nightborn", "master")));

  static final KitRare SPEAR =
      new KitRare(
          Identifier.of("nightborn", "boar_spear"),
          0.25F,
          List.of(Identifier.of("nightborn", "veteran"), Identifier.of("nightborn", "master")),
          Optional.of(Identifier.of("nightborn", "hunting_knife")));

  @ParameterizedTest(name = "roll {0}: {1}")
  @CsvSource({"0.0, 0", "0.49, 0", "0.5, 1", "0.74, 1", "0.75, -1", "0.99, -1"})
  @DisplayName("one roll picks among the rare weapons by their chances, in order")
  void pick(final float roll, final int picked) {
    assertEquals(picked, KitRare.pick(List.of(SAW, SPEAR), roll));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "nightborn:hunting_knife, nightborn:hunting_knife, nightborn:hunting_knife",
    "minecraft:crossbow, nightborn:hunting_knife, minecraft:crossbow"
  })
  @DisplayName("a rare weapon stands in for the item it names, else the kit's main hand")
  void replaces(final String mainHand, final String spear, final String saw) {
    assertEquals(Identifier.of(spear), SPEAR.replaces(Identifier.of(mainHand)));
    assertEquals(Identifier.of(saw), SAW.replaces(Identifier.of(mainHand)));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"veteran, true", "master, true", "hunter, false", "initiate, false", "'', false"})
  @DisplayName("only a Veteran or Master wields it")
  void wields(final String rank, final boolean wields) {
    assertEquals(
        wields,
        SAW.wields(
            rank.isEmpty() ? Optional.empty() : Optional.of(Identifier.of("nightborn", rank))));
  }
}
