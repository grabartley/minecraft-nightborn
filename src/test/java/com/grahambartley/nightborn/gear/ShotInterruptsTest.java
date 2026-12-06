package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.sound.NightbornSounds;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ShotInterruptsTest {

  @ParameterizedTest(name = "{0} ticks: staggers {1}")
  @CsvSource({"40, true", "1, true", "0, false"})
  @DisplayName("a shot staggers a wind-up only when its gun gives it a stagger, so shot never does")
  void staggers(final int ticks, final boolean staggers) {
    assertEquals(
        staggers,
        new ShotInterrupts.Kind(GunItems.MUSKETOON, ticks, NightbornSounds.HAND_CROSSBOW_INTERRUPT)
            .staggers());
  }
}
