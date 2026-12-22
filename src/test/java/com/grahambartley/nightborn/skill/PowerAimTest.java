package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.skill.PowerUse.Verdict;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PowerAimTest {

  @ParameterizedTest(name = "found [{0}]: {1}")
  @CsvSource({"cow, READY", ", UNSEEN"})
  @DisplayName("an aim that finds something casts on it, and one that finds nothing is refused")
  void at(final String found, final Verdict verdict) {
    final List<String> cast = new ArrayList<>();
    final PowerAim aim = PowerAim.at(Optional.ofNullable(found), Verdict.UNSEEN, cast::add);
    aim.cast().run();
    assertEquals(verdict, aim.verdict());
    assertEquals(Stream.ofNullable(found).toList(), cast);
  }

  @ParameterizedTest(name = "{0} with {1}: {2}, casts {3}")
  @CsvSource({
    "READY, READY, READY, 2",
    "READY, NO_SCENE, NO_SCENE, 0",
    "NO_SCENE, READY, NO_SCENE, 0",
    "SMOTHERED, NO_STAKE, NO_STAKE, 0",
    "UNLOADED, NO_STAKE, NO_STAKE, 0",
    "UNSEEN, NO_GROUND, UNSEEN, 0"
  })
  @DisplayName(
      "a power of several kinds is refused for the reason that comes first, and casts all or none")
  void all(final Verdict first, final Verdict second, final Verdict expected, final int casts) {
    final List<Verdict> cast = new ArrayList<>();
    final PowerAim aim =
        PowerAim.all(
            Stream.of(first, second)
                .map(verdict -> aim(verdict, () -> cast.add(verdict)))
                .toList());
    aim.cast().run();
    assertEquals(expected, aim.verdict());
    assertEquals(casts, cast.size());
  }

  private static PowerAim aim(final Verdict verdict, final Runnable cast) {
    return verdict == Verdict.READY ? PowerAim.ready(cast) : PowerAim.refused(verdict);
  }
}
