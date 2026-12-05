package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gun.GunItems;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ShotRowsTest {

  @Test
  @DisplayName("each weapon counts its shots and interrupts under its own name")
  void names() {
    assertEquals("wheellock pistol shot", ShotRows.shot(GunItems.WHEELLOCK_PISTOL));
    assertEquals("wheellock pistol interrupt", ShotRows.interrupt(GunItems.WHEELLOCK_PISTOL));
    assertEquals("hand crossbow shot", ShotRows.shot(GearItems.HAND_CROSSBOW));
  }

  @Test
  @DisplayName("a row is read for every weapon that fired, with its interrupts beside it")
  void rows() {
    final List<ShotRows.Row> rows =
        ShotRows.of(
                "adult-hunter-1, hunters",
                Map.of(
                    "hand crossbow shot", 40,
                    "hand crossbow interrupt", 10,
                    "wheellock pistol shot", 12,
                    "nightborn:slayer/quick_shot", 3))
            .stream()
            .sorted(Comparator.comparing(ShotRows.Row::weapon))
            .toList();
    assertEquals(
        List.of(
            new ShotRows.Row("adult-hunter-1, hunters", "hand crossbow", 40, 10),
            new ShotRows.Row("adult-hunter-1, hunters", "wheellock pistol", 12, 0)),
        rows);
  }

  @ParameterizedTest(name = "{0} shots, {1} interrupts: {2}")
  @CsvSource({"40, 10, 0.25", "12, 0, 0.0", "0, 0, 0.0", "3, 3, 1.0"})
  @DisplayName("the share is interrupts over shots, and none when nothing fired")
  void share(final int shots, final int interrupts, final double share) {
    assertEquals(share, new ShotRows.Row("m", "w", shots, interrupts).share(), 1.0E-9);
  }
}
