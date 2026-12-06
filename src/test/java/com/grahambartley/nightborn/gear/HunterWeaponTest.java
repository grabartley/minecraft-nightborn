package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.trick.TrickForm;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HunterWeaponTest {

  private static final Path WEAPONS =
      Path.of("src/main/resources/data/nightborn/nightborn/hunter_weapon");

  @ParameterizedTest(name = "{0} x{1}: {2}")
  @CsvSource({"7.0, 4.0, 28.0", "6.0, 2.0, 12.0", "5.0, 1.0, 5.0"})
  @DisplayName("a window blow deals the weapon's multiple of its damage")
  void multipliesInsideAWindow(final float amount, final double multiplier, final float dealt) {
    assertEquals(dealt, new HunterWeapon(multiplier, 0.0F).windowBlow(amount), 1.0E-4F);
  }

  @ParameterizedTest(name = "bonus {0}, vampire {1}: {2}")
  @CsvSource({"2.0, true, 2.0", "2.0, false, 0.0", "0.0, true, 0.0"})
  @DisplayName("the blade's extra damage lands only on a vampire")
  void bonusOnlyOnAVampire(final float bonus, final boolean vampire, final float dealt) {
    assertEquals(dealt, new HunterWeapon(1.0, bonus).vampireBonus(vampire));
  }

  @ParameterizedTest(name = "{0}: x{1}, +{2}")
  @CsvSource({
    "hunting_knife, 10.0, 2.0",
    "silver_sword, 5.0, 0.0",
    "silver_axe, 5.0, 0.0",
    "ashen_silver_sword, 5.0, 0.0",
    "ashen_silver_axe, 5.0, 0.0"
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

  @ParameterizedTest(name = "{0} {1}: x{2}, +{3}")
  @CsvSource({
    "saw_blade, SHORT, 7.5, 2.0",
    "saw_blade, LONG, 7.5, 2.0",
    "silver_saw_blade, LONG, 7.5, 3.0",
    "ashen_silver_saw_blade, SHORT, 7.5, 4.0"
  })
  @DisplayName("a trick weapon's window multiplier and vampire damage come from its form")
  void formsDecide(
      final String item, final TrickForm form, final double multiplier, final float bonus)
      throws IOException {
    final HunterWeapon weapon =
        HunterWeapon.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(WEAPONS.resolve(item + ".json"))))
            .getOrThrow()
            .in(form);
    assertEquals(multiplier, weapon.windowMultiplier());
    assertEquals(bonus, weapon.vampireDamage());
    assertEquals(true, weapon.trick().isPresent());
    assertEquals(new BleedRule(12, 3, 6), weapon.bleed().orElseThrow());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"SHORT", "LONG"})
  @DisplayName("a plain weapon is the same in either form")
  void plainIgnoresForm(final TrickForm form) {
    assertEquals(new HunterWeapon(4.0, 2.0F), new HunterWeapon(4.0, 2.0F).in(form));
  }

  @ParameterizedTest(name = "{0} {1}: x{2}, +{3}")
  @CsvSource({
    "silver_chain, SHORT, 7.5, 2.0",
    "silver_chain, LONG, 1.0, 2.0",
    "ashen_silver_chain, SHORT, 7.5, 3.0",
    "ashen_silver_chain, LONG, 1.0, 3.0"
  })
  @DisplayName(
      "a chain lashes coiled at seven and a half times through a window and casts loose at plain")
  void chains(final String item, final TrickForm form, final double multiplier, final float bonus)
      throws IOException {
    final HunterWeapon weapon =
        HunterWeapon.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(WEAPONS.resolve(item + ".json"))))
            .getOrThrow()
            .in(form);
    assertEquals(multiplier, weapon.windowMultiplier());
    assertEquals(bonus, weapon.vampireDamage());
    assertEquals(true, weapon.bleed().isEmpty());
  }

  @ParameterizedTest(name = "{0} {1}: x{2}, +{3}")
  @CsvSource({
    "boar_spear, SHORT, 7.5, 2.0, true",
    "boar_spear, LONG, 7.5, 2.0, true",
    "silver_boar_spear, LONG, 7.5, 3.0, false",
    "ashen_silver_boar_spear, SHORT, 7.5, 4.0, false"
  })
  @DisplayName(
      "a spear thrusts at seven and a half times through a window, never bleeds, and only the iron one drops")
  void spears(
      final String item,
      final TrickForm form,
      final double multiplier,
      final float bonus,
      final boolean drops)
      throws IOException {
    final HunterWeapon weapon =
        HunterWeapon.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(WEAPONS.resolve(item + ".json"))))
            .getOrThrow()
            .in(form);
    assertEquals(multiplier, weapon.windowMultiplier());
    assertEquals(bonus, weapon.vampireDamage());
    assertEquals(true, weapon.bleed().isEmpty());
    assertEquals(
        drops
            ? Optional.of(
                new RareDrop(
                    0.08F,
                    0.1F,
                    0.4F,
                    Optional.of(Identifier.of("nightborn", "boar_spear_pattern")),
                    0.1F))
            : Optional.empty(),
        weapon.drop());
  }

  @ParameterizedTest(name = "{0} {1}: +{2}")
  @CsvSource({
    "censer_flail, SHORT, 2.5",
    "censer_flail, LONG, 2.5",
    "silver_censer_flail, SHORT, 3.5",
    "silver_censer_flail, LONG, 3.5",
    "ashen_silver_censer_flail, SHORT, 4.5",
    "ashen_silver_censer_flail, LONG, 4.5"
  })
  @DisplayName("every censer grade lays the same smoke and burns sixty swings to a charge")
  void censers(
      final String item, final com.grahambartley.nightborn.trick.TrickForm form, final float bonus)
      throws IOException {
    final HunterWeapon weapon =
        HunterWeapon.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(WEAPONS.resolve(item + ".json"))))
            .getOrThrow()
            .in(form);
    assertEquals(7.5, weapon.windowMultiplier());
    assertEquals(bonus, weapon.vampireDamage());
    assertEquals(new SmokeRule(1.25, 80, 25, 20, 3, 60), weapon.smoke().orElseThrow());
  }
}
