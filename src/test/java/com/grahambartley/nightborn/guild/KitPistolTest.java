package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KitPistolTest {

  private static final Identifier IRON = Identifier.of("nightborn", "iron_ball");
  private static final Identifier SILVER = Identifier.of("nightborn", "silver_ball");

  @ParameterizedTest(name = "chance {0}, roll {1}: {2}")
  @CsvSource({
    "0.3333, 0.0, true",
    "0.3333, 0.33, true",
    "0.3333, 0.3333, false",
    "0.3333, 0.9, false",
    "0.0, 0.0, false",
    "1.0, 0.999, true"
  })
  @DisplayName("a kit carries its pistol on a roll under its chance")
  void carried(final float chance, final float roll, final boolean carried) {
    assertEquals(
        carried,
        new KitPistol(
                Identifier.of("nightborn", "wheellock_pistol"), chance, 6, IRON, Optional.empty())
            .carried(roll));
  }

  @ParameterizedTest(name = "raid round {0}, silver raid {1}: {2}")
  @CsvSource({
    "true, true, nightborn:silver_ball",
    "true, false, nightborn:iron_ball",
    "false, true, nightborn:iron_ball",
    "false, false, nightborn:iron_ball"
  })
  @DisplayName("a raid led by a veteran loads its raid round, every other fight its plain one")
  void roundFor(final boolean raidRound, final boolean silverRaid, final String round) {
    final KitPistol pistol =
        new KitPistol(
            Identifier.of("nightborn", "wheellock_pistol"),
            0.5F,
            6,
            IRON,
            raidRound ? Optional.of(SILVER) : Optional.empty());
    assertEquals(Identifier.of(round), pistol.roundFor(silverRaid));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"item\": \"nightborn:wheellock_pistol\", \"chance\": 0.3333, \"rounds\": 6, \"round\": \"nightborn:iron_ball\", \"raid_round\": \"nightborn:silver_ball\"}|true",
        "{\"item\": \"nightborn:wheellock_pistol\", \"chance\": 1, \"rounds\": 64, \"round\": \"nightborn:iron_ball\"}|true",
        "{\"item\": \"nightborn:wheellock_pistol\", \"chance\": 1.5, \"rounds\": 6, \"round\": \"nightborn:iron_ball\"}|false",
        "{\"item\": \"nightborn:wheellock_pistol\", \"chance\": 0.5, \"rounds\": 0, \"round\": \"nightborn:iron_ball\"}|false",
        "{\"item\": \"nightborn:wheellock_pistol\", \"chance\": 0.5, \"rounds\": 65, \"round\": \"nightborn:iron_ball\"}|false",
        "{\"item\": \"nightborn:wheellock_pistol\", \"chance\": 0.5, \"rounds\": 6}|false",
        "{\"chance\": 0.5, \"rounds\": 6, \"round\": \"nightborn:iron_ball\"}|false"
      })
  @DisplayName(
      "the kit's pistol reads from data only with a gun, a chance, a round and 1 to 64 rounds")
  void reads(final String json, final boolean valid) {
    assertEquals(
        valid,
        KitPistol.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).result().isPresent());
  }

  @ParameterizedTest(name = "{0} rounds")
  @CsvSource({"1", "6", "64"})
  @DisplayName("a kit pistol saves and loads unchanged")
  void roundTrips(final int rounds) {
    final KitPistol pistol =
        new KitPistol(
            Identifier.of("nightborn", "wheellock_pistol"),
            0.25F,
            rounds,
            IRON,
            Optional.of(SILVER));
    final KitPistol back =
        KitPistol.CODEC
            .parse(
                JsonOps.INSTANCE,
                KitPistol.CODEC.encodeStart(JsonOps.INSTANCE, pistol).getOrThrow())
            .getOrThrow();
    assertEquals(pistol, back);
    assertTrue(back.raidRound().isPresent());
  }
}
