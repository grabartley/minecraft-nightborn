package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class HunterKitTest {

  private static final Path KITS =
      Path.of("src/main/resources/data/nightborn/nightborn/hunter_kit");
  private static final Identifier KNIFE = id("hunting_knife");
  private static final Identifier CROSSBOW = Identifier.of("minecraft", "crossbow");
  private static final Identifier STAKE = id("wooden_stake");
  private static final Identifier GOLD = id("gold_crucifix");

  private static Identifier id(final String path) {
    return Identifier.of("nightborn", path);
  }

  private static HunterKit seeker(final int bolts) {
    return new HunterKit(
        Optional.of(id("seeker")),
        CROSSBOW,
        Optional.of(KNIFE),
        Optional.of(id("stake_bolt")),
        bolts,
        Optional.of(STAKE),
        Optional.of(HunterKit.Carry.BELT),
        Optional.empty(),
        Optional.empty(),
        0,
        4.0,
        6.0);
  }

  private static HunterKit faithful() {
    return new HunterKit(
        Optional.of(id("faithful")),
        KNIFE,
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.of(STAKE),
        Optional.of(HunterKit.Carry.OFF_HAND),
        Optional.empty(),
        Optional.empty(),
        3,
        0.0,
        0.0);
  }

  static Map<Identifier, HunterKit> shipped() throws IOException {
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
    return kits;
  }

  static Stream<Map.Entry<Identifier, HunterKit>> shippedKits() throws IOException {
    return shipped().entrySet().stream();
  }

  @ParameterizedTest(name = "{0}: main {1}, off {2}")
  @CsvSource({
    "FIGHT, minecraft:crossbow, nightborn:hunting_knife",
    "CLOSE, nightborn:hunting_knife, ''",
    "FINISH, nightborn:wooden_stake, nightborn:hunting_knife"
  })
  @DisplayName("a seeker shoots with the crossbow, closes with the knife and finishes with a stake")
  void seekerHands(final HunterKit.Grip grip, final String main, final String off) {
    final HunterKit kit = seeker(16);
    assertEquals(Identifier.of(main), kit.main(grip));
    assertEquals(
        off.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(off)),
        kit.off(grip, Optional.of(GOLD)));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"FIGHT", "CLOSE", "FINISH"})
  @DisplayName("a kit that keeps its crucifix in hand holds it whatever the main hand does")
  void crucifixStaysInTheOffHand(final HunterKit.Grip grip) {
    assertEquals(Optional.of(GOLD), faithful().off(grip, Optional.of(GOLD)));
    assertEquals(Optional.empty(), seeker(16).off(HunterKit.Grip.CLOSE, Optional.of(GOLD)));
  }

  @ParameterizedTest(name = "bolt {0}, bolts {1}, hand crossbow {2}: pouch {3}, ranged {4}")
  @CsvSource({
    "true, 16, '', true, true",
    "true, 0, '', false, false",
    "false, 16, '', false, false",
    "true, 8, OFF_HAND, true, false",
    "true, 16, BELT, true, true"
  })
  @DisplayName("a kit shoots from the main hand only when its bolts are not for an off-hand bow")
  void isRangedOnlyWithBolts(
      final boolean bolt,
      final int bolts,
      final String handCrossbow,
      final boolean pouch,
      final boolean ranged) {
    final HunterKit kit = handCrossbowKit(bolt, bolts, handCrossbow, Optional.empty());
    assertEquals(pouch, kit.pouch());
    assertEquals(ranged, kit.ranged());
  }

  @ParameterizedTest(name = "carried {0}, {1}: off hand {2}")
  @CsvSource({
    "OFF_HAND, FIGHT, nightborn:hand_crossbow",
    "OFF_HAND, CLOSE, nightborn:hand_crossbow",
    "OFF_HAND, FINISH, nightborn:hand_crossbow",
    "BELT, FIGHT, nightborn:hunting_knife",
    "BELT, CLOSE, nightborn:hand_crossbow",
    "BELT, FINISH, nightborn:hunting_knife"
  })
  @DisplayName("a hand crossbow in hand stays there, and one at the belt is drawn to fight close")
  void handCrossbowInTheOffHand(
      final HunterKit.Carry carried, final HunterKit.Grip grip, final String off) {
    final HunterKit kit = handCrossbowKit(true, 8, carried.name(), Optional.of(KNIFE));
    assertEquals(Optional.of(Identifier.of(off)), kit.off(grip, Optional.of(GOLD)));
    assertEquals(carried == HunterKit.Carry.OFF_HAND, kit.handCrossbowInHand());
  }

  private static HunterKit handCrossbowKit(
      final boolean bolt,
      final int bolts,
      final String handCrossbow,
      final Optional<Identifier> offHand) {
    return new HunterKit(
        Optional.empty(),
        CROSSBOW,
        offHand,
        bolt ? Optional.of(id("stake_bolt")) : Optional.empty(),
        bolts,
        Optional.empty(),
        Optional.empty(),
        handCrossbow.isEmpty()
            ? Optional.empty()
            : Optional.of(HunterKit.Carry.valueOf(handCrossbow)),
        Optional.empty(),
        0,
        0.0,
        0.0);
  }

  @ParameterizedTest(name = "holding {0} for {1}: swaps {2}")
  @CsvSource({
    "nightborn:hunting_knife, FIGHT, false",
    "nightborn:hunting_knife, FINISH, true",
    "nightborn:wooden_stake, FINISH, false",
    "nightborn:wooden_stake, FIGHT, true",
    "'', FINISH, false"
  })
  @DisplayName("a hunter swaps only when it holds the wrong item for its grip")
  void swapsOnlyWhenHoldingTheWrongOne(
      final String held, final HunterKit.Grip grip, final boolean swaps) {
    assertEquals(
        swaps,
        faithful()
            .swaps(held.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(held)), grip));
  }

  @ParameterizedTest(name = "drawn before {0}, {1} blocks, reachable {2}: drawn {3}")
  @CsvSource({
    "false, 2.0, true, false",
    "false, 4.0, true, false",
    "false, 6.0, true, true",
    "false, 2.0, false, true",
    "true, 4.0, true, true",
    "true, 3.0, true, false",
    "true, 1.0, true, false",
    "true, 1.0, false, true"
  })
  @DisplayName("a belt weapon is drawn out of reach and put back once the foe is close")
  void beltWeaponIsDrawnOutOfReach(
      final boolean wasDrawn, final double distance, final boolean reachable, final boolean drawn) {
    assertEquals(drawn, belted().drawsAtReach(wasDrawn, distance, reachable));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "FIGHT, nightborn:silver_sword",
    "REACH, nightborn:silver_chain",
    "CLOSE, nightborn:silver_sword",
    "FINISH, nightborn:silver_stake"
  })
  @DisplayName("a belted kit holds its belt weapon only at reach")
  void beltedKitHoldsItsBeltWeaponOnlyAtReach(final HunterKit.Grip grip, final String held) {
    assertEquals(Identifier.of(held), belted().main(grip));
  }

  @ParameterizedTest(name = "{0} blocks")
  @CsvSource({"2.0", "9.0"})
  @DisplayName("a kit with no belt weapon never draws one")
  void kitWithoutBeltWeaponNeverDraws(final double distance) {
    assertEquals(false, faithful().drawsAtReach(true, distance, false));
    assertEquals(
        Identifier.of("nightborn", "hunting_knife"), faithful().main(HunterKit.Grip.REACH));
  }

  private static HunterKit belted() {
    return new HunterKit(
        Optional.empty(),
        Identifier.of("nightborn", "silver_sword"),
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.of(Identifier.of("nightborn", "silver_stake")),
        Optional.of(HunterKit.Carry.BELT),
        Optional.empty(),
        Optional.empty(),
        3,
        0.0,
        0.0,
        List.of(),
        Optional.of(new KitBeltWeapon(Identifier.of("nightborn", "silver_chain"), 5.0, 3.0)),
        Optional.empty());
  }

  static Stream<Arguments> table() {
    return Stream.of(
        Arguments.of("slayer", "nightborn:hunting_knife", "", "belt", "off_hand", 0, 8),
        Arguments.of("faithful", "nightborn:hunting_knife", "", "off_hand", "", 3, 0),
        Arguments.of("trapper", "nightborn:hunting_knife", "", "belt", "off_hand", 0, 8),
        Arguments.of(
            "seeker", "minecraft:crossbow", "nightborn:hunting_knife", "belt", "belt", 0, 16),
        Arguments.of("master", "nightborn:silver_sword", "", "off_hand", "", 3, 0));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("table")
  @DisplayName("the shipped kits match the kit table")
  void shippedKitsMatchTheTable(
      final String name,
      final String main,
      final String off,
      final String crucifix,
      final String handCrossbow,
      final int holyWater,
      final int bolts)
      throws IOException {
    final HunterKit kit = shipped().get(id(name));
    assertEquals(Identifier.of(main), kit.mainHand(), name);
    assertEquals(
        off.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(off)), kit.offHand(), name);
    assertEquals(crucifix, kit.crucifix().orElseThrow().asString(), name);
    assertEquals(handCrossbow, kit.handCrossbow().map(HunterKit.Carry::asString).orElse(""), name);
    assertEquals(holyWater, kit.holyWater(), name);
    assertEquals(bolts, kit.bolts(), name);
  }

  @ParameterizedTest(name = "musketoon {0}: {1}, {2} rounds of {3}, raid {4}")
  @CsvSource({
    "true, nightborn:musketoon, 4, nightborn:iron_shot, nightborn:silver_shot, 0.25",
    "false, nightborn:wheellock_pistol, 6, nightborn:iron_ball, nightborn:silver_ball, 0.3333"
  })
  @DisplayName(
      "a Master carries a musketoon one time in four, or else its pistol, with its own rounds")
  void masterGuns(
      final boolean musketoon,
      final String item,
      final int rounds,
      final String round,
      final String raidRound,
      final float chance)
      throws IOException {
    final KitGun gun = shipped().get(id("master")).gun(musketoon).orElseThrow();
    assertEquals(Identifier.of(item), gun.item());
    assertEquals(rounds, gun.rounds());
    assertEquals(Identifier.of(round), gun.roundFor(false));
    assertEquals(Identifier.of(raidRound), gun.roundFor(true));
    assertEquals(chance, gun.chance());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedKits")
  @DisplayName("every shipped kit keeps a stake to finish and never fights with it")
  void everyShippedKitFinishesWithAStake(final Map.Entry<Identifier, HunterKit> kit) {
    final HunterKit shipped = kit.getValue();
    assertTrue(shipped.stake().isPresent(), kit.getKey() + " keeps a stake");
    assertTrue(
        shipped.main(HunterKit.Grip.FINISH).getPath().contains("stake"), kit.getKey().toString());
    assertTrue(
        !shipped.main(HunterKit.Grip.FIGHT).getPath().contains("stake"), kit.getKey().toString());
    assertTrue(
        !shipped.main(HunterKit.Grip.CLOSE).getPath().contains("stake"), kit.getKey().toString());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedKits")
  @DisplayName("every shipped path kit follows the path it is named after")
  void everyPathKitFollowsItsPath(final Map.Entry<Identifier, HunterKit> kit) {
    kit.getValue()
        .path()
        .ifPresent(path -> assertEquals(kit.getKey(), path, "kit " + kit.getKey()));
  }

  private static final Identifier VETERAN = Identifier.of("nightborn", "veteran");

  private static HunterKit slayer() {
    return new HunterKit(
        Optional.of(Identifier.of("nightborn", "slayer")),
        KNIFE,
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.of(Identifier.of("nightborn", "wooden_stake")),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        0,
        0.0,
        0.0,
        List.of(
            new KitRare(Identifier.of("nightborn", "saw_blade"), 0.5F, List.of(VETERAN)),
            new KitRare(Identifier.of("nightborn", "boar_spear"), 0.25F, List.of(VETERAN))),
        Optional.empty(),
        Optional.empty());
  }

  private static HunterKit seeker() {
    return new HunterKit(
        Optional.of(Identifier.of("nightborn", "seeker")),
        Identifier.of("minecraft", "crossbow"),
        Optional.of(KNIFE),
        Optional.empty(),
        0,
        Optional.of(Identifier.of("nightborn", "wooden_stake")),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        0,
        4.0,
        6.0,
        List.of(
            new KitRare(
                Identifier.of("nightborn", "boar_spear"),
                0.25F,
                List.of(VETERAN),
                Optional.of(KNIFE),
                0)),
        Optional.empty(),
        Optional.empty());
  }

  @ParameterizedTest(name = "carried {0}, rank {1}, {2}: {3}")
  @CsvSource({
    "0, veteran, FIGHT, nightborn:saw_blade",
    "1, veteran, FIGHT, nightborn:boar_spear",
    "0, hunter, FIGHT, nightborn:hunting_knife",
    "-1, veteran, FIGHT, nightborn:hunting_knife",
    "2, veteran, FIGHT, nightborn:hunting_knife",
    "0, veteran, FINISH, nightborn:wooden_stake",
    "1, veteran, CLOSE, nightborn:hunting_knife",
    "0, veteran, CLOSE, nightborn:hunting_knife"
  })
  @DisplayName(
      "a Veteran who rolled a rare weapon fights with it, closes with the knife and finishes with"
          + " the stake")
  void rareMainHand(
      final int carried, final String rank, final HunterKit.Grip grip, final String expected) {
    final HunterKit kit = slayer();
    final Optional<KitRare> rare = kit.rare(carried, Optional.of(Identifier.of("nightborn", rank)));
    assertEquals(Identifier.of(expected), kit.main(grip, rare));
    assertEquals(
        false,
        kit.swaps(Optional.of(Identifier.of(expected)), grip, rare),
        "holding what the grip wants needs no swap");
  }

  @ParameterizedTest(name = "{0}: main {1}, off {2}")
  @CsvSource({
    "FIGHT, minecraft:crossbow, nightborn:boar_spear",
    "CLOSE, nightborn:boar_spear, ''",
    "FINISH, nightborn:wooden_stake, nightborn:boar_spear"
  })
  @DisplayName("a rare weapon carried in place of the knife goes wherever the knife would")
  void rareInPlaceOfTheKnife(final HunterKit.Grip grip, final String main, final String off) {
    final HunterKit kit = seeker();
    final Optional<KitRare> rare = kit.rare(0, Optional.of(VETERAN));
    assertEquals(Identifier.of(main), kit.main(grip, rare));
    assertEquals(
        off.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(off)),
        kit.off(grip, Optional.empty(), rare));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "slayer, nightborn:saw_blade 0.5 none, nightborn:boar_spear 0.25 none",
    "seeker, nightborn:boar_spear 0.25 nightborn:hunting_knife, none"
  })
  @DisplayName("the shipped Slayer and Seeker kits carry their rare weapons at their chances")
  void shippedRares(final String name, final String first, final String second) throws IOException {
    final List<String> rares =
        shipped().get(id(name)).rareWeapons().stream()
            .map(
                rare ->
                    rare.item()
                        + " "
                        + rare.chance()
                        + " "
                        + rare.inPlaceOf().map(Identifier::toString).orElse("none"))
            .toList();
    assertEquals(Stream.of(first, second).filter(rare -> !rare.equals("none")).toList(), rares);
  }
}
