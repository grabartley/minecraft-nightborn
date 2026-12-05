package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.entry.RegistryEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WindowBlowsTest {

  @ParameterizedTest(name = "vampire {0}, melee {1}, held {2}: window {3}")
  @CsvSource({
    "true, true, true, true",
    "true, true, false, false",
    "true, false, true, false",
    "false, true, true, false"
  })
  @DisplayName("a window blow is a direct melee blow on a held vampire")
  void opensOnlyOnAHeldVampire(
      final boolean vampire, final boolean melee, final boolean held, final boolean window) {
    assertEquals(window, WindowBlows.window(vampire, melee, held));
  }

  @ParameterizedTest(name = "landed at {0}, now {1}, same blow {2}: earned {3}")
  @CsvSource({
    "100, 100, true, true",
    "100, 100, false, false",
    "100, 101, true, false",
    "99, 100, true, false"
  })
  @DisplayName("only the blow that landed in the window shows and severs, and only in its tick")
  void onlyTheLandingBlowEarnsTheWindow(
      final long landedAt, final long now, final boolean sameBlow, final boolean earned) {
    final DamageSource blow = blow();
    assertEquals(
        earned,
        WindowBlows.earned(new WindowBlows.Landed(landedAt, blow), now, sameBlow ? blow : blow()));
  }

  @ParameterizedTest(name = "now {0}")
  @CsvSource({"0", "100"})
  @DisplayName("a vampire never struck in a window has earned nothing")
  void nothingLandedEarnsNothing(final long now) {
    assertEquals(false, WindowBlows.earned(null, now, blow()));
  }

  private static DamageSource blow() {
    return new DamageSource(RegistryEntry.of(new DamageType("test", 0.0F)));
  }
}
