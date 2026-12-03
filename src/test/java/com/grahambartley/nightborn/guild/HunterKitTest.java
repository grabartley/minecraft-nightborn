package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class HunterKitTest {

  private static final Path KITS =
      Path.of("src/main/resources/data/nightborn/nightborn/hunter_kit");

  private static Identifier id(final String path) {
    return Identifier.of("nightborn", path);
  }

  private static HunterKit kit(final boolean bolt, final int weight) {
    return new HunterKit(
        id("weapon"),
        Optional.empty(),
        bolt ? Optional.of(id("bolt")) : Optional.empty(),
        Optional.empty(),
        false,
        weight);
  }

  private static final Map<Identifier, HunterKit> SAMPLE =
      Map.of(id("a_stake"), kit(false, 3), id("b_crossbow"), kit(true, 1));

  static Stream<Map.Entry<Identifier, HunterKit>> shippedKits() throws IOException {
    final Map<Identifier, HunterKit> kits = new TreeMap<>();
    try (Stream<Path> files = Files.list(KITS)) {
      for (final Path file : files.toList()) {
        kits.put(
            id(file.getFileName().toString().replace(".json", "")),
            HunterKit.CODEC
                .parse(JsonOps.INSTANCE, JsonParser.parseString(Files.readString(file)))
                .getOrThrow());
      }
    }
    return kits.entrySet().stream();
  }

  @ParameterizedTest(name = "roll {0}: {1}")
  @CsvSource({"0.0, a_stake", "0.74, a_stake", "0.76, b_crossbow", "0.99, b_crossbow"})
  void picksAKitByWeight(final double roll, final String picked) {
    assertEquals(Optional.of(id(picked)), HunterKit.pick(SAMPLE, roll));
  }

  @ParameterizedTest(name = "roll {0}")
  @CsvSource({"0.0", "0.5", "0.99"})
  void neverPicksAKitWeightedNothingForAnOrdinaryHunter(final double roll) {
    assertEquals(
        Optional.of(id("b_crossbow")),
        HunterKit.pick(Map.of(id("a_raid"), kit(false, 0), id("b_crossbow"), kit(true, 1)), roll));
  }

  @ParameterizedTest(name = "roll {0}")
  @CsvSource({"0.0", "0.99"})
  void picksNothingWhenThereAreNoKits(final double roll) {
    assertEquals(Optional.empty(), HunterKit.pick(Map.of(), roll));
  }

  @ParameterizedTest(name = "finisher {0}, finishing {1} -> {2}")
  @CsvSource({"stake, false, sword", "stake, true, stake", "'', true, sword", "'', false, sword"})
  @DisplayName("a kit fights with its weapon and draws its finisher only to finish")
  void handsTheFinisherOnlyToFinish(
      final String finisher, final boolean finishing, final String held) {
    final HunterKit kit =
        new HunterKit(
            id("sword"),
            finisher.isEmpty() ? Optional.empty() : Optional.of(id(finisher)),
            Optional.empty(),
            Optional.empty(),
            false,
            1);
    assertEquals(id(held), kit.hand(finishing));
  }

  @ParameterizedTest(name = "armed {0}, wields {1}, holding {2}, finishing {3} -> swaps {4}")
  @CsvSource({
    "true, true, sword, false, false",
    "true, true, sword, true, true",
    "true, true, stake, true, false",
    "true, true, stake, false, true",
    "true, true, '', true, false",
    "false, true, sword, true, false",
    "true, false, sword, true, false"
  })
  @DisplayName(
      "an armed hunter that can wield its kit swaps only when it holds the wrong one of the two")
  void swapsOnlyWhenHoldingTheWrongOne(
      final boolean armed,
      final boolean wields,
      final String held,
      final boolean finishing,
      final boolean swaps) {
    final HunterKit kit =
        new HunterKit(
            id("sword"), Optional.of(id("stake")), Optional.empty(), Optional.empty(), false, 1);
    assertEquals(
        swaps,
        kit.swaps(
            armed,
            wields,
            held == null || held.isEmpty() ? Optional.empty() : Optional.of(id(held)),
            finishing));
  }

  @ParameterizedTest(name = "bolt {0}: ranged {0}")
  @CsvSource({"true", "false"})
  void isRangedOnlyWithABolt(final boolean bolt) {
    assertEquals(bolt, kit(bolt, 1).ranged());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedKits")
  void everyShippedKitFinishesAVampireWithAStake(final Map.Entry<Identifier, HunterKit> kit) {
    final HunterKit shipped = kit.getValue();
    final Identifier finisher = shipped.bolt().orElse(shipped.hand(true));
    assertTrue(finisher.getPath().contains("stake"), kit.getKey() + " ends with " + finisher);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedKits")
  @DisplayName("every melee kit fights with a sword and keeps its stake to finish")
  void everyMeleeKitFightsWithASword(final Map.Entry<Identifier, HunterKit> kit) {
    final HunterKit shipped = kit.getValue();
    if (!shipped.ranged()) {
      assertEquals(
          Identifier.of("minecraft", "iron_sword"), shipped.hand(false), kit.getKey().toString());
      assertTrue(shipped.finisher().isPresent(), kit.getKey() + " keeps a finisher");
    }
  }
}
