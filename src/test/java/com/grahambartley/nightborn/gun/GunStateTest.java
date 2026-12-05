package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunStateTest {

  private static GunState state(final int powder, final boolean round, final int steps) {
    return new GunState(
        powder, round ? new ItemStack(GunItems.IRON_BALL) : ItemStack.EMPTY, steps, 0, 0);
  }

  @ParameterizedTest(
      name = "powder {0}, round {1}, steps {2}: loaded {3}, dry {4}, takes powder {5}")
  @CsvSource({
    "20, true, 3, true, false, false",
    "20, false, 3, false, false, false",
    "20, true, 2, false, false, false",
    "0, false, 0, false, true, true",
    "0, false, 1, false, true, false",
    "0, true, 3, true, true, false",
    "5, false, 0, false, false, false"
  })
  @DisplayName(
      "a gun is loaded only with a rammed ball, and takes powder only when dry and unprimed")
  void reads(
      final int powder,
      final boolean round,
      final int steps,
      final boolean loaded,
      final boolean dry,
      final boolean takesPowder) {
    final GunState gun = state(powder, round, steps);
    assertEquals(loaded, gun.loaded());
    assertEquals(dry, gun.dry());
    assertEquals(takesPowder, gun.takesPowder());
  }

  @ParameterizedTest(name = "{0} shots a powder")
  @CsvSource({"20", "1", "64"})
  @DisplayName("a full load spends one shot of powder and one ball, and a shot fouls the bore")
  void loadsAndFires(final int shots) {
    final GunState primed = GunState.EMPTY.filled(shots).primed();
    assertEquals(shots - 1, primed.powder());
    assertEquals(GunState.PRIMED, primed.steps());
    final GunState seated = primed.seated(new ItemStack(GunItems.SILVER_BALL, 7));
    assertEquals(1, seated.round().getCount());
    assertTrue(seated.round().isOf(GunItems.SILVER_BALL));
    final GunState loaded = seated.rammed();
    assertTrue(loaded.loaded());
    final GunState fired = loaded.fired();
    assertEquals(new GunState(shots - 1, ItemStack.EMPTY, 0, 1, 1), fired);
  }

  @ParameterizedTest(name = "fouling {0}, sparks {1}")
  @CsvSource({"0, 0", "7, 3", "30, 254"})
  @DisplayName("a misfire keeps the ball, water takes it, and cleaning clears only the fouling")
  void misfiresDrownsAndCleans(final int fouling, final int sparks) {
    final GunState loaded =
        new GunState(4, new ItemStack(GunItems.IRON_BALL), GunState.STEPS, fouling, sparks);
    assertEquals(
        new GunState(4, loaded.round(), GunState.STEPS, fouling, sparks + 1), loaded.misfired());
    assertEquals(new GunState(4, ItemStack.EMPTY, 0, fouling, sparks), loaded.drowned());
    assertEquals(new GunState(4, loaded.round(), GunState.STEPS, 0, sparks), loaded.cleaned());
  }

  @ParameterizedTest(name = "powder {0}, steps {1}, fouling {2}, sparks {3}")
  @CsvSource({
    "-3, -1, -2, 256, 0, 0, 0, 0",
    "5, 9, 4, 255, 5, 3, 4, 255",
    "0, 2, 0, -1, 0, 2, 0, 255"
  })
  @DisplayName("out of range values are held in range and the spark count wraps")
  void clamps(
      final int powder,
      final int steps,
      final int fouling,
      final int sparks,
      final int keptPowder,
      final int keptSteps,
      final int keptFouling,
      final int keptSparks) {
    final GunState gun = new GunState(powder, ItemStack.EMPTY, steps, fouling, sparks);
    assertEquals(
        new GunState(keptPowder, ItemStack.EMPTY, keptSteps, keptFouling, keptSparks), gun);
  }

  @ParameterizedTest(name = "powder {0}, steps {1}, fouling {2}, sparks {3}, round {4}")
  @CsvSource({"0, 0, 0, 0, false", "13, 3, 9, 200, true", "1, 2, 30, 4, true"})
  @DisplayName("the gun's state saves and loads unchanged")
  void roundTrips(
      final int powder, final int steps, final int fouling, final int sparks, final boolean round) {
    final GunState gun =
        new GunState(
            powder,
            round ? new ItemStack(GunItems.SILVER_BALL) : ItemStack.EMPTY,
            steps,
            fouling,
            sparks);
    assertEquals(
        gun,
        GunState.CODEC
            .parse(JsonOps.INSTANCE, GunState.CODEC.encodeStart(JsonOps.INSTANCE, gun).getOrThrow())
            .getOrThrow());
    assertEquals(
        gun.hashCode(), new GunState(powder, gun.round(), steps, fouling, sparks).hashCode());
  }
}
