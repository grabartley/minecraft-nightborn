package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.dismember.BodyState;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MaimedFlightTest {

  @ParameterizedTest(name = "cut at {0}, judged {1}: {2}")
  @CsvSource({"100, -1, true", "100, 100, false", "200, 100, true"})
  @DisplayName("each new cut is judged once")
  void judges(final long cutAt, final long judged, final boolean judges) {
    assertEquals(judges, MaimedFlight.judges(cutAt, judged));
  }

  @ParameterizedTest(name = "judged {0}")
  @CsvSource({"-1", "100"})
  @DisplayName("a body never cut has nothing to judge")
  void neverCut(final long judged) {
    assertEquals(false, MaimedFlight.judges(BodyState.NEVER, judged));
  }

  @ParameterizedTest(name = "stands {0}, chance {1}, roll {2}: {3}")
  @CsvSource({
    "false, 80, 0.0, true",
    "false, 80, 0.79, true",
    "false, 80, 0.8, false",
    "false, 80, 0.99, false",
    "false, 0, 0.0, false",
    "false, 100, 0.999, true",
    "true, 100, 0.0, false",
    "true, 80, 0.5, false"
  })
  @DisplayName("a maimed mob flees by its chance, and one that stands never does")
  void flees(final boolean stands, final int chance, final double roll, final boolean flees) {
    assertEquals(flees, MaimedFlight.flees(stands, chance, roll));
  }

  @ParameterizedTest(name = "alive {0}, {1} blocks off, well away at {2}: {3}")
  @CsvSource({
    "true, 5, 14, true",
    "true, 13.9, 14, true",
    "true, 14, 14, false",
    "true, 30, 14, false",
    "false, 2, 14, false"
  })
  @DisplayName("the threat is near while it lives and is closer than well away")
  void threatNear(
      final boolean alive, final double distance, final int wellAway, final boolean near) {
    assertEquals(near, MaimedFlight.threatNear(alive, distance, wellAway));
  }

  @ParameterizedTest(name = "bleeding {0}, threat near {1}: ends {2}")
  @CsvSource({
    "false, false, true",
    "true, false, false",
    "false, true, false",
    "true, true, false"
  })
  @DisplayName("a flight ends only once the wound has closed and the threat is well away")
  void ends(final boolean bleeding, final boolean threatNear, final boolean ends) {
    assertEquals(ends, MaimedFlight.ends(bleeding, threatNear));
  }

  @ParameterizedTest(name = "self {0}, threat {1}, home {2}: {3}")
  @CsvSource({
    "0, 10, -20, true",
    "0, -10, -20, false",
    "0, 30, 20, false",
    "0, -5, 20, true",
    "0, 0, 20, true"
  })
  @DisplayName("a fleeing mob heads home unless the threat stands nearer home than it does")
  void headsHome(final double self, final double threat, final double home, final boolean heads) {
    assertEquals(
        heads,
        MaimedFlight.headsHome(
            new Vec3d(self, 64, 0), new Vec3d(threat, 64, 0), new Vec3d(home, 64, 0)));
  }
}
