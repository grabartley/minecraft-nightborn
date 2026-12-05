package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.Arrays;
import java.util.List;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ReloadTest {

  private static GunState gun(final int powder, final int steps, final boolean round) {
    return new GunState(
        powder, round ? new ItemStack(GunItems.IRON_BALL) : ItemStack.EMPTY, steps, 0, 0);
  }

  @ParameterizedTest(name = "powder {0}, steps {1}, round {2}: {3}")
  @CsvSource({
    "20, 0, false, PRIME SEAT RAM",
    "0, 0, false, POWDER PRIME SEAT RAM",
    "0, 1, false, SEAT RAM",
    "5, 2, true, RAM",
    "5, 3, true, ''"
  })
  @DisplayName("a reload picks up where a broken one stopped, and an empty charge adds a step")
  void left(final int powder, final int steps, final boolean round, final String expected) {
    final List<Reload.Step> wanted =
        expected.isEmpty()
            ? List.of()
            : Arrays.stream(expected.split(" ")).map(Reload.Step::valueOf).toList();
    assertEquals(wanted, Reload.left(gun(powder, steps, round)));
  }

  @ParameterizedTest(name = "powder {0}, steps {1}, gunpowder {2}, ball {3}: {4}")
  @CsvSource({
    "20, 0, false, true, true",
    "20, 0, false, false, false",
    "0, 0, false, true, false",
    "0, 0, true, true, true",
    "0, 1, false, true, true",
    "0, 2, false, false, true",
    "5, 3, true, true, false"
  })
  @DisplayName("a reload starts only with the powder and ball its steps still need")
  void ready(
      final int powder,
      final int steps,
      final boolean gunpowder,
      final boolean ball,
      final boolean ready) {
    assertEquals(ready, Reload.ready(gun(powder, steps, steps >= 2), gunpowder, ball));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"POWDER, prime", "PRIME, prime", "SEAT, seat", "RAM, ram"})
  @DisplayName("each step shows its own clip")
  void cue(final Reload.Step step, final String cue) {
    assertEquals(cue, Reload.cue(step));
  }

  @ParameterizedTest(name = "{0}s at x{1}: {2} ticks a step")
  @CsvSource({"8, 1, 53", "8, 1.33, 71", "6.75, 1, 45", "0, 1, 1", "8, 0.5, 53", "-2, 1, 1"})
  @DisplayName("the three steps share the reload time, stretched by fouling")
  void stepTicks(final float seconds, final double stretch, final int ticks) {
    assertEquals(ticks, Reload.stepTicks(seconds, stretch));
  }

  @ParameterizedTest(name = "{0} ticks used of {1}: {2}")
  @CsvSource({"0, 53, false", "52, 53, false", "53, 53, true", "106, 53, true", "54, 53, false"})
  @DisplayName("a step ends each time its length has passed")
  void stepEnds(final int used, final int step, final boolean ends) {
    assertEquals(ends, Reload.stepEnds(used, step));
  }

  @ParameterizedTest(name = "reloading {0}, other hand {1}: {2}")
  @CsvSource({"true, true, true", "true, false, false", "false, true, false"})
  @DisplayName("a blow from the other hand pauses a reload")
  void pausedBy(final boolean reloading, final boolean otherHand, final boolean paused) {
    assertEquals(paused, Reload.pausedBy(reloading, otherHand));
  }

  @ParameterizedTest(name = "{0} ticks: {1}s")
  @CsvSource({"160, 8.0", "0, 0.0", "30, 1.5"})
  @DisplayName("ticks read as seconds")
  void seconds(final int ticks, final float seconds) {
    assertEquals(seconds, Reload.seconds(ticks));
  }
}
