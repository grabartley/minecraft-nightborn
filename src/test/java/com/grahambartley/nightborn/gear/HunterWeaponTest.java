package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HunterWeaponTest {

  private static final Path WEAPONS =
      Path.of("src/main/resources/data/nightborn/nightborn/hunter_weapon");

  @ParameterizedTest(name = "{0} x{1}, window {2}: {3}")
  @CsvSource({
    "7.0, 4.0, true, 28.0",
    "7.0, 4.0, false, 7.0",
    "6.0, 2.0, true, 12.0",
    "5.0, 1.0, true, 5.0"
  })
  @DisplayName("a window blow deals the weapon's multiple of its damage")
  void multipliesInsideAWindow(
      final float amount, final double multiplier, final boolean window, final float dealt) {
    assertEquals(dealt, new HunterWeapon(multiplier, 0.0F).windowBlow(amount, window), 1.0E-4F);
  }

  @ParameterizedTest(name = "bonus {0}, vampire {1}: {2}")
  @CsvSource({"2.0, true, 2.0", "2.0, false, 0.0", "0.0, true, 0.0"})
  @DisplayName("the blade's extra damage lands only on a vampire")
  void bonusOnlyOnAVampire(final float bonus, final boolean vampire, final float dealt) {
    assertEquals(dealt, new HunterWeapon(1.0, bonus).vampireBonus(vampire));
  }

  @ParameterizedTest(name = "{0}: x{1}, +{2}")
  @CsvSource({
    "hunting_knife, 4.0, 2.0",
    "silver_sword, 2.0, 0.0",
    "silver_axe, 2.0, 0.0",
    "ashen_silver_sword, 2.0, 0.0",
    "ashen_silver_axe, 2.0, 0.0"
  })
  @DisplayName("the shipped hunter weapons carry the defaults")
  void shippedDefaults(final String item, final double multiplier, final float bonus)
      throws IOException {
    final HunterWeapon weapon =
        HunterWeapon.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(WEAPONS.resolve(item + ".json"))))
            .getOrThrow();
    assertEquals(multiplier, weapon.windowMultiplier());
    assertEquals(bonus, weapon.vampireDamage());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"'{}', 1.0, 0.0", "'{\"window_multiplier\": 3.0}', 3.0, 0.0"})
  @DisplayName("an item with no data, or a field left out, is an ordinary weapon")
  void plainByDefault(final String json, final double multiplier, final float bonus) {
    final HunterWeapon weapon =
        HunterWeapon.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(multiplier, weapon.windowMultiplier());
    assertEquals(bonus, weapon.vampireDamage());
    assertEquals(1.0, HunterWeapon.PLAIN.windowMultiplier());
  }
}
