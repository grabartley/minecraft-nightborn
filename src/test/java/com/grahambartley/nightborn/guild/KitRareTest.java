package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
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
          Optional.of(Identifier.of("nightborn", "hunting_knife")),
          0);

  @ParameterizedTest(name = "roll {0}: {1}")
  @CsvSource({"0.0, 0", "0.49, 0", "0.5, 1", "0.74, 1", "0.75, -1", "0.99, -1"})
  @DisplayName("one roll picks among the rare weapons by their chances, in order")
  void pick(final float roll, final int picked) {
    assertEquals(picked, KitRare.pick(List.of(SAW, SPEAR), roll));
  }

  @ParameterizedTest(name = "chances {0}: {1}")
  @CsvSource({"'0.5 0.25', true", "'0.75 0.25', true", "'0.75 0.5', false", "'1.5', false"})
  @DisplayName("a kit's rare weapon chances add up to at most one")
  void chancesFit(final String chances, final boolean fits) {
    assertEquals(
        fits,
        KitRare.fits(
            java.util.Arrays.stream(chances.split(" "))
                .map(
                    chance ->
                        new KitRare(Identifier.of("nightborn", "saw_blade"), 0.0F, List.of())
                            .withChance(Float.parseFloat(chance)))
                .toList()));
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
        KitRare.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow().refills());
  }
}
