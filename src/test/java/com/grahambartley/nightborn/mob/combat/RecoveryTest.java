package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.mob.stage.StageRecovery;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RecoveryTest {

  private static final StageRecovery ADULT = new StageRecovery(50, 15, 6, 8, 8, 12, 16);
  private static final StageRecovery FLEDGLING = new StageRecovery(0, 15, 6, 8, 8, 12, 16);

  private static List<Double> distances(final String spec) {
    return spec.isBlank()
        ? List.of()
        : Arrays.stream(spec.split(" ")).map(Double::parseDouble).toList();
  }

  @ParameterizedTest(
      name = "fledgling {0}, resting {1}, warded {2}, freed {3}, health {4}, hurt {5}: {6}")
  @CsvSource({
    "false, false, false, false, 100, false, false",
    "false, false, true, false, 100, false, true",
    "false, false, false, true, 100, false, true",
    "false, false, false, false, 49, true, true",
    "false, false, false, false, 49, false, false",
    "false, false, false, false, 50, true, false",
    "false, true, true, true, 10, true, false",
    "true, false, false, false, 10, true, false",
    "true, false, true, false, 100, false, true",
    "true, false, false, true, 100, false, true"
  })
  @DisplayName(
      "a vampire breaks off before a raised crucifix, after a hold, or when badly hurt and still"
          + " being hit, unless it is resting, and a fledgling never for health")
  void starts(
      final boolean fledgling,
      final boolean resting,
      final boolean warded,
      final boolean freed,
      final int health,
      final boolean hurt,
      final boolean starts) {
    assertEquals(
        starts,
        Recovery.starts(fledgling ? FLEDGLING : ADULT, resting, warded, freed, health, hurt));
  }

  @ParameterizedTest(name = "gained {0}%, {1} ticks, foe near {2}: ends {3}")
  @CsvSource({
    "0, 0, true, false",
    "14.9, 119, true, false",
    "15, 10, true, true",
    "0, 120, true, true",
    "0, 10, false, true"
  })
  @DisplayName("recovering ends on 15% health back, after six seconds, or with no foe near")
  void ends(final float gained, final int ticks, final boolean foeNear, final boolean ends) {
    assertEquals(ends, Recovery.ends(ADULT, gained, ticks, foeNear));
  }

  @ParameterizedTest(name = "age {0}, last hit {1}: {2}")
  @CsvSource({"100, 80, true", "100, 79, false", "100, 100, true", "100, 0, false"})
  @DisplayName("a vampire counts as hurt lately for a second after a hit")
  void hurtLately(final int age, final int lastAttacked, final boolean lately) {
    assertEquals(lately, Recovery.hurtLately(age, lastAttacked));
  }

  @ParameterizedTest(name = "was held {0}, until {1}, now {2}: freed {3}")
  @CsvSource({
    "true, 100, 100, true",
    "true, 100, 110, true",
    "true, 100, 111, false",
    "true, 120, 110, false",
    "false, 100, 105, false"
  })
  @DisplayName("a vampire counts as freed for half a second after a hold on it ends")
  void freed(final boolean wasHeld, final long until, final long now, final boolean freed) {
    assertEquals(freed, Recovery.freed(wasHeld, until, now, CheckPace.TICKS));
  }

  @ParameterizedTest(name = "from {0} to {1} of {2}: {3}%")
  @CsvSource({"20, 35, 100, 15", "20, 20, 100, 0", "30, 20, 100, -10", "10, 20, 0, 0"})
  @DisplayName("health regained is a share of the vampire's whole health")
  void gainedPercent(final float from, final float now, final float max, final float gained) {
    assertEquals(gained, Recovery.gainedPercent(from, now, max), 1.0E-4);
  }

  @ParameterizedTest(name = "foes at [{0}]: near {1}")
  @CsvSource({"'', false", "'17', false", "'16', true", "'20 4', true"})
  @DisplayName("a foe within sixteen blocks keeps the vampire recovering")
  void foeNear(final String foes, final boolean near) {
    assertEquals(near, Recovery.foeNear(distances(foes), ADULT));
  }

  @ParameterizedTest(name = "foes at [{0}]: misfit {1}")
  @CsvSource({"'8', 0", "'12', 0", "'10 9', 0", "'6', 2", "'14', 2", "'5 15', 6", "'', 0"})
  @DisplayName("a spot fits when every foe it can see is eight to twelve blocks away")
  void misfit(final String foes, final double misfit) {
    assertEquals(misfit, Recovery.misfit(distances(foes), ADULT), 1.0E-9);
  }

  @ParameterizedTest(name = "rest {0}s: {1} ticks")
  @CsvSource({"8, 160", "0, 0"})
  @DisplayName("a vampire waits its stage's rest before it breaks off again")
  void restTicks(final int seconds, final int ticks) {
    assertEquals(ticks, Recovery.restTicks(new StageRecovery(50, 15, 6, seconds, 8, 12, 16)));
  }
}
