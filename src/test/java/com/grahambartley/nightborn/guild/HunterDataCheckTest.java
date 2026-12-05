package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HunterDataCheckTest {

  private static final Identifier STAKE = Identifier.of("nightborn", "stake");
  private static final Identifier CROSSBOW = Identifier.of("nightborn", "crossbow");
  private static final Identifier BOLT = Identifier.of("nightborn", "bolt");
  private static final Identifier GONE = Identifier.of("nightborn", "gone");
  private static final Identifier KIT = Identifier.of("nightborn", "kit");

  private static final Map<Identifier, HunterLook> EVERY_RIG =
      Map.of(
          Identifier.of("nightborn", "man"),
          new HunterLook(HunterRig.MALE, STAKE, 1),
          Identifier.of("nightborn", "woman"),
          new HunterLook(HunterRig.FEMALE, STAKE, 1),
          Identifier.of("nightborn", "master"),
          new HunterLook(HunterRig.GUILD_MASTER, STAKE, 1),
          Identifier.of("nightborn", "veteran_man"),
          new HunterLook(HunterRig.VETERAN_MALE, STAKE, 1),
          Identifier.of("nightborn", "veteran_woman"),
          new HunterLook(HunterRig.VETERAN_FEMALE, STAKE, 1));

  private static final Identifier CRUCIFIX = Identifier.of("nightborn", "crucifix");
  private static final Identifier KNIFE = Identifier.of("nightborn", "knife");
  private static final Identifier SLAYER = Identifier.of("nightborn", "slayer");
  private static final Identifier SEEKER = Identifier.of("nightborn", "seeker");
  private static final Set<Identifier> PATHS = Set.of(SLAYER);

  private static HunterKit kit(final Identifier weapon, final Identifier bolt) {
    return kit(weapon, bolt, STAKE, SLAYER, Optional.empty());
  }

  private static HunterKit kit(
      final Identifier weapon,
      final Identifier bolt,
      final Identifier stake,
      final Identifier path,
      final Optional<Identifier> offHand) {
    return new HunterKit(
        Optional.ofNullable(path),
        weapon,
        offHand,
        Optional.ofNullable(bolt),
        bolt == null ? 0 : 16,
        Optional.ofNullable(stake),
        Optional.of(offHand.isPresent() ? HunterKit.Carry.OFF_HAND : HunterKit.Carry.BELT),
        Optional.empty(),
        0,
        0.0,
        0.0);
  }

  static Stream<Arguments> data() {
    return Stream.of(
        Arguments.of("good data", EVERY_RIG, Map.of(KIT, kit(KNIFE, null)), List.of(), List.of()),
        Arguments.of(
            "a good crossbow kit",
            EVERY_RIG,
            Map.of(KIT, kit(CROSSBOW, BOLT)),
            List.of(),
            List.of()),
        Arguments.of(
            "no looks or kits",
            Map.of(),
            Map.of(),
            List.of(),
            List.of(
                "there is no male hunter look",
                "there is no female hunter look",
                "there is no guild_master hunter look",
                "there is no veteran_male hunter look",
                "there is no veteran_female hunter look",
                "there are no hunter kits",
                "no kit follows the path nightborn:slayer")),
        Arguments.of(
            "a weapon that is not an item",
            EVERY_RIG,
            Map.of(KIT, kit(GONE, null)),
            List.of(),
            List.of("nightborn:kit uses nightborn:gone, which is not an item")),
        Arguments.of(
            "a kit on a path that does not exist",
            EVERY_RIG,
            Map.of(KIT, kit(KNIFE, null, STAKE, SEEKER, Optional.empty())),
            List.of(),
            List.of(
                "nightborn:kit follows nightborn:seeker, which is not a hunter path",
                "no kit follows the path nightborn:slayer")),
        Arguments.of(
            "a finisher that is not a stake",
            EVERY_RIG,
            Map.of(KIT, kit(KNIFE, null, KNIFE, SLAYER, Optional.empty())),
            List.of(),
            List.of("nightborn:kit finishes with nightborn:knife, which is not a stake")),
        Arguments.of(
            "a crucifix and a weapon in one off hand",
            EVERY_RIG,
            Map.of(KIT, kit(KNIFE, null, STAKE, SLAYER, Optional.of(KNIFE))),
            List.of(),
            List.of("nightborn:kit holds both its crucifix and nightborn:knife in its off hand")),
        Arguments.of(
            "a rank crucifix that wards nothing",
            EVERY_RIG,
            Map.of(KIT, kit(KNIFE, null)),
            List.of(BOLT),
            List.of("a hunter raises nightborn:bolt, which is not a crucifix")),
        Arguments.of(
            "a bolt with no crossbow",
            EVERY_RIG,
            Map.of(KIT, kit(KNIFE, BOLT)),
            List.of(),
            List.of("nightborn:kit has a bolt but nightborn:knife is not a crossbow")),
        Arguments.of(
            "a bolt with none carried",
            EVERY_RIG,
            Map.of(
                KIT,
                new HunterKit(
                    Optional.of(SLAYER),
                    CROSSBOW,
                    Optional.empty(),
                    Optional.of(BOLT),
                    0,
                    Optional.of(STAKE),
                    Optional.of(HunterKit.Carry.BELT),
                    Optional.empty(),
                    0,
                    0.0,
                    0.0)),
            List.of(),
            List.of("nightborn:kit has a bolt but carries no bolts")),
        Arguments.of(
            "a knife kit with a hand crossbow in its off hand",
            EVERY_RIG,
            Map.of(
                KIT,
                new HunterKit(
                    Optional.of(SLAYER),
                    KNIFE,
                    Optional.empty(),
                    Optional.of(BOLT),
                    8,
                    Optional.of(STAKE),
                    Optional.of(HunterKit.Carry.BELT),
                    Optional.of(HunterKit.Carry.OFF_HAND),
                    0,
                    0.0,
                    0.0)),
            List.of(),
            List.of()),
        Arguments.of(
            "a hand crossbow with no bolts",
            EVERY_RIG,
            Map.of(
                KIT,
                new HunterKit(
                    Optional.of(SLAYER),
                    KNIFE,
                    Optional.empty(),
                    Optional.of(BOLT),
                    0,
                    Optional.of(STAKE),
                    Optional.of(HunterKit.Carry.BELT),
                    Optional.of(HunterKit.Carry.OFF_HAND),
                    0,
                    0.0,
                    0.0)),
            List.of(),
            List.of(
                "nightborn:kit has a bolt but carries no bolts",
                "nightborn:kit carries a hand crossbow but no bolts")),
        Arguments.of(
            "a hand crossbow and a crucifix in one off hand",
            EVERY_RIG,
            Map.of(
                KIT,
                new HunterKit(
                    Optional.of(SLAYER),
                    KNIFE,
                    Optional.empty(),
                    Optional.of(BOLT),
                    8,
                    Optional.of(STAKE),
                    Optional.of(HunterKit.Carry.OFF_HAND),
                    Optional.of(HunterKit.Carry.OFF_HAND),
                    0,
                    0.0,
                    0.0)),
            List.of(),
            List.of("nightborn:kit holds its hand crossbow and something else in its off hand")));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("data")
  void raisesAProblemForEachThingADataPackGotWrong(
      final String name,
      final Map<Identifier, HunterLook> looks,
      final Map<Identifier, HunterKit> kits,
      final List<Identifier> crucifixes,
      final List<String> problems) {
    assertEquals(
        problems,
        HunterDataCheck.problems(
            looks,
            kits,
            PATHS,
            crucifixes,
            new HunterDataCheck.Items(
                Set.of(STAKE, CROSSBOW, BOLT, CRUCIFIX, KNIFE)::contains,
                CROSSBOW::equals,
                CRUCIFIX::equals,
                STAKE::equals)));
  }
}
