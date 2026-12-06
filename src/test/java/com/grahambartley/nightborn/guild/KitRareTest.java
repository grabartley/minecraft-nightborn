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

  @ParameterizedTest(name = "roll {0}: {1}")
  @CsvSource({"0.0, true", "0.49, true", "0.5, false", "0.9, false"})
  @DisplayName("half of all carriers roll the rare weapon")
  void carried(final float roll, final boolean carried) {
    assertEquals(carried, SAW.carried(roll));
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

  @ParameterizedTest(name = "{0}: {1} refills")
  @CsvSource({
    "'{\"item\":\"nightborn:saw_blade\",\"chance\":0.5,\"ranks\":[]}', 0",
    "'{\"item\":\"nightborn:censer_flail\",\"chance\":0.5,\"ranks\":[],\"refills\":2}', 2"
  })
  @DisplayName("a rare weapon carries the spare fuel its kit names, and none when it names none")
  void refills(final String json, final int refills) {
    assertEquals(
        refills,
        KitRare.CODEC
            .parse(
                com.mojang.serialization.JsonOps.INSTANCE,
                com.google.gson.JsonParser.parseString(json))
            .getOrThrow()
            .refills());
  }
}
