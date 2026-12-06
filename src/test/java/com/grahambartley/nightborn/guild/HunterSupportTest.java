package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.mob.brain.ActionReadiness;
import com.grahambartley.nightborn.skill.PowerUse;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HunterSupportTest {

  private static final double WARD_RANGE = 6.0;

  @ParameterizedTest(name = "foe {0}, busy {1}, can throw {2}: ready {3}")
  @CsvSource({
    "true, false, true, true",
    "true, false, false, false",
    "true, true, true, false",
    "false, false, true, false"
  })
  @DisplayName("holy water is on offer to a hunter facing a foe with a flask ready to throw")
  void holyWater(
      final boolean foe, final boolean busy, final boolean canThrow, final boolean ready) {
    final List<ActionReadiness> actions =
        HunterSupport.actions(
            true,
            false,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            new HunterSupport.Moment(foe, 5.0, busy, canThrow, false, false),
            WARD_RANGE);
    assertEquals(
        List.of(
            new ActionReadiness(
                HunterSupport.HOLY_WATER,
                verdict(ready),
                HunterActionTimer.THROW_COOLDOWN_TICKS,
                false)),
        actions);
  }

  @ParameterizedTest(
      name = "foe {0}, {1} blocks, busy {2}, raised {3}, resting {4}: ready {5}, running {6}")
  @CsvSource({
    "true, 3.9, false, false, false, true, false",
    "true, 6.0, false, false, false, true, false",
    "true, 6.1, false, false, false, false, false",
    "true, 4.0, true, false, false, false, false",
    "false, 4.0, false, false, false, false, false",
    "true, 4.0, false, true, false, true, true",
    "true, 8.0, false, true, false, false, false",
    "true, 4.0, false, false, true, false, false"
  })
  @DisplayName(
      "the crucifix is on offer at a foe in its reach unless it is resting, and runs while raised")
  void crucifix(
      final boolean foe,
      final double distance,
      final boolean busy,
      final boolean raised,
      final boolean resting,
      final boolean ready,
      final boolean running) {
    assertEquals(
        List.of(new ActionReadiness(HunterSupport.CRUCIFIX, verdict(ready), 0, running)),
        HunterSupport.actions(
            false,
            true,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            new HunterSupport.Moment(foe, distance, busy, true, raised, resting),
            WARD_RANGE));
  }

  @ParameterizedTest(name = "foe {0}, busy {1}, loaded {2}: ready {3}")
  @CsvSource({
    "true, false, true, true",
    "true, false, false, false",
    "true, true, true, false",
    "false, false, true, false"
  })
  @DisplayName("a loaded hand crossbow is on offer to a free hunter facing a foe")
  void handCrossbow(
      final boolean foe, final boolean busy, final boolean loaded, final boolean ready) {
    assertEquals(
        List.of(new ActionReadiness(HunterSupport.HAND_CROSSBOW_ACTION, verdict(ready), 0, false)),
        HunterSupport.actions(
            false,
            false,
            Optional.of(loaded),
            Optional.empty(),
            Optional.empty(),
            new HunterSupport.Moment(foe, 5.0, busy, true, false, false),
            WARD_RANGE));
  }

  @ParameterizedTest(name = "foe {0}, busy {1}, loaded {2}: ready {3}")
  @CsvSource({
    "true, false, true, true",
    "true, false, false, false",
    "true, true, true, false",
    "false, false, true, false"
  })
  @DisplayName("a loaded pistol is on offer to a free hunter facing a foe")
  void pistol(final boolean foe, final boolean busy, final boolean loaded, final boolean ready) {
    assertEquals(
        List.of(new ActionReadiness(HunterSupport.PISTOL_ACTION, verdict(ready), 0, false)),
        HunterSupport.actions(
            false,
            false,
            Optional.empty(),
            Optional.of(loaded),
            Optional.empty(),
            new HunterSupport.Moment(foe, 5.0, busy, true, false, false),
            WARD_RANGE));
  }

  @ParameterizedTest(name = "foe {0}, busy {1}, clear {2}: ready {3}")
  @CsvSource({
    "true, false, true, true",
    "true, false, false, false",
    "true, true, true, false",
    "false, false, true, false"
  })
  @DisplayName("a loaded musketoon with no ally in its cone is on offer to a free hunter")
  void musketoon(final boolean foe, final boolean busy, final boolean clear, final boolean ready) {
    assertEquals(
        List.of(new ActionReadiness(HunterSupport.MUSKETOON_ACTION, verdict(ready), 0, false)),
        HunterSupport.actions(
            false,
            false,
            Optional.empty(),
            Optional.empty(),
            Optional.of(clear),
            new HunterSupport.Moment(foe, 5.0, busy, true, false, false),
            WARD_RANGE));
  }

  @ParameterizedTest(name = "holy water {0}, crucifix {1}, hand crossbow {2}: {3}")
  @CsvSource({
    "true, true, true, 'nightborn:holy_water nightborn:crucifix nightborn:hand_crossbow'",
    "true, true, false, 'nightborn:holy_water nightborn:crucifix'",
    "true, false, false, 'nightborn:holy_water'",
    "false, true, false, 'nightborn:crucifix'",
    "false, false, true, 'nightborn:hand_crossbow'",
    "false, false, false, ''"
  })
  @DisplayName("a hunter is offered only what its kit carries")
  void offersWhatTheKitCarries(
      final boolean holyWater,
      final boolean crucifix,
      final boolean handCrossbow,
      final String ids) {
    assertEquals(
        ids.isEmpty() ? List.of() : List.of(ids.split(" ")).stream().map(Identifier::of).toList(),
        HunterSupport.actions(
                holyWater,
                crucifix,
                handCrossbow ? Optional.of(true) : Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                new HunterSupport.Moment(true, 5.0, false, true, false, false),
                WARD_RANGE)
            .stream()
            .map(ActionReadiness::id)
            .toList());
  }

  private static PowerUse.Verdict verdict(final boolean ready) {
    return ready ? PowerUse.Verdict.READY : PowerUse.Verdict.COOLING;
  }

  @ParameterizedTest(name = "trick {0}, changing {1}, opens {2}, foe {3}, busy {4}: {5}")
  @CsvSource({
    "true, false, true, true, false, READY",
    "true, true, true, true, false, COOLING",
    "true, false, false, true, false, COOLING",
    "true, false, true, false, false, COOLING",
    "true, false, true, true, true, COOLING",
    "false, false, true, true, false, NONE"
  })
  @DisplayName(
      "changing form is on offer to a hunter holding a trick weapon that may change and facing a foe")
  void changeForm(
      final boolean trick,
      final boolean changing,
      final boolean opens,
      final boolean foe,
      final boolean busy,
      final String verdict) {
    assertEquals(
        verdict.equals("NONE")
            ? Optional.empty()
            : Optional.of(
                new ActionReadiness(
                    HunterSupport.CHANGE_FORM, verdict(verdict.equals("READY")), 0, false)),
        HunterSupport.changeForm(
            trick, changing, opens, new HunterSupport.Moment(foe, 3.0, busy, true, false, false)));
  }

  @ParameterizedTest(name = "casts {0}, casting {1}, cooling {2}, foe {3}, busy {4}: {5}")
  @CsvSource({
    "true, false, false, true, false, READY",
    "true, true, false, true, false, COOLING",
    "true, false, true, true, false, COOLING",
    "true, false, false, false, false, COOLING",
    "true, false, false, true, true, COOLING",
    "false, false, false, true, false, NONE"
  })
  @DisplayName("a cast is on offer to a hunter whose chain is shaken loose, ready and facing a foe")
  void cast(
      final boolean casts,
      final boolean casting,
      final boolean cooling,
      final boolean foe,
      final boolean busy,
      final String verdict) {
    assertEquals(
        verdict.equals("NONE")
            ? Optional.empty()
            : Optional.of(
                new ActionReadiness(
                    HunterSupport.TRICK_CAST, verdict(verdict.equals("READY")), 0, false)),
        HunterSupport.cast(
            casts, casting, cooling, new HunterSupport.Moment(foe, 3.0, busy, true, false, false)));
  }
}
