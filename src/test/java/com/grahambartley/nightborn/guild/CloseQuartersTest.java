package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CloseQuartersTest {

  private static final HunterKit SEEKER =
      new HunterKit(
          Optional.empty(),
          Identifier.of("minecraft", "crossbow"),
          Optional.of(Identifier.of("nightborn", "hunting_knife")),
          Optional.of(Identifier.of("nightborn", "stake_bolt")),
          16,
          Optional.of(Identifier.of("nightborn", "wooden_stake")),
          Optional.empty(),
          Optional.empty(),
          Optional.empty(),
          0,
          4.0,
          6.0);

  @ParameterizedTest(
      name = "was close {0}, shoots {1}, bolts {2}, reachable {3}, at {4}: close {5}")
  @CsvSource({
    "false, true, true, true, 8.0, false",
    "false, true, true, true, 5.0, false",
    "false, true, true, true, 4.0, true",
    "true, true, true, true, 5.0, true",
    "true, true, true, true, 6.0, true",
    "true, true, true, true, 6.5, false",
    "false, true, false, true, 12.0, true",
    "true, false, true, true, 1.0, false",
    "false, true, true, false, 2.0, false",
    "true, true, true, false, 3.0, false",
    "false, true, false, false, 2.0, true",
    "false, false, true, false, 2.0, false"
  })
  @DisplayName(
      "a shooter closes inside 4 blocks, stays close until beyond 6, closes when out, and keeps"
          + " shooting a foe it cannot reach")
  void closesAndStandsOff(
      final boolean wasClose,
      final boolean shoots,
      final boolean boltsLeft,
      final boolean reachable,
      final double distance,
      final boolean close) {
    assertEquals(
        close, CloseQuarters.closes(wasClose, shoots, boltsLeft, reachable, distance, 4.0, 6.0));
  }

  @ParameterizedTest(name = "risen {0} above, on the ground {1}: reachable {2}")
  @CsvSource({
    "0.0, true, true",
    "5.0, true, true",
    "1.5, false, true",
    "2.0, false, true",
    "2.1, false, false",
    "4.0, false, false",
    "-3.0, false, true"
  })
  @DisplayName("a foe on the ground or no more than 2 blocks up can be reached with a blade")
  void reachable(final double rise, final boolean grounded, final boolean reachable) {
    assertEquals(reachable, CloseQuarters.reachable(rise, grounded));
  }

  @ParameterizedTest(name = "steps {0}")
  @CsvSource({"'8,5,3.5,5,6,7', 'FIGHT,FIGHT,CLOSE,CLOSE,CLOSE,FIGHT'", "'3,3', 'CLOSE,FINISH'"})
  @DisplayName("a seeker walks from shooting to the knife and back, and finishing wins")
  void gripsAcrossAFight(final String distances, final String grips) {
    final CloseQuarters quarters = new CloseQuarters();
    final String[] steps = distances.split(",");
    final String[] wanted = grips.split(",");
    for (int i = 0; i < steps.length; i++) {
      final boolean finishing = wanted[i].equals("FINISH");
      assertEquals(
          HunterKit.Grip.valueOf(wanted[i]),
          quarters.grip(SEEKER, true, Double.parseDouble(steps[i]), true, finishing),
          "step " + i);
    }
  }

  private static final HunterKit LEADER =
      new HunterKit(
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

  @ParameterizedTest(name = "steps {0}")
  @CsvSource({
    "'2,6,4,3,2', 'true,true,true,true,true', 'FIGHT,REACH,REACH,FIGHT,FIGHT'",
    "'2,2,2', 'true,false,true', 'FIGHT,REACH,FIGHT'",
    "'8,2', 'true,true', 'REACH,FINISH'"
  })
  @DisplayName(
      "a raid leader draws its chain for a foe out of reach and goes back to the sword up close,"
          + " and finishing wins")
  void leaderDrawsItsChainOutOfReach(
      final String distances, final String reachables, final String grips) {
    final CloseQuarters quarters = new CloseQuarters();
    final String[] steps = distances.split(",");
    final String[] reach = reachables.split(",");
    final String[] wanted = grips.split(",");
    for (int i = 0; i < steps.length; i++) {
      final boolean finishing = wanted[i].equals("FINISH");
      assertEquals(
          HunterKit.Grip.valueOf(wanted[i]),
          quarters.grip(
              LEADER,
              false,
              Double.parseDouble(steps[i]),
              Boolean.parseBoolean(reach[i]),
              finishing),
          "step " + i);
    }
  }
}
