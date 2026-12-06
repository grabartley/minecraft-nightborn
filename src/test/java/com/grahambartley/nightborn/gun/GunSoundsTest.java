package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.sound.NightbornSounds;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunSoundsTest {

  @ParameterizedTest(name = "{0}, fouled {1}: {2}")
  @CsvSource({
    "POWDER, false, item.gun.powder",
    "POWDER, true, item.gun.powder",
    "PRIME, false, item.wheellock_pistol.prime",
    "PRIME, true, item.wheellock_pistol.prime_fouled",
    "SEAT, false, item.wheellock_pistol.seat",
    "SEAT, true, item.wheellock_pistol.seat_fouled",
    "RAM, false, item.wheellock_pistol.ram",
    "RAM, true, item.wheellock_pistol.ram_fouled"
  })
  @DisplayName("each reload step plays its own sound, a grittier one once the bore is fouled")
  void step(final Reload.Step step, final boolean fouled, final String path) {
    final SoundEvent sound = PistolItem.SOUNDS.step(step, fouled);
    assertSame(
        net.minecraft.registry.Registries.SOUND_EVENT.get(
            net.minecraft.util.Identifier.of("nightborn", path)),
        sound);
  }

  @Test
  @DisplayName("the shot carries to 48 blocks, and the interrupt is the shared stagger sound")
  void shotAndInterrupt() {
    assertSame(NightbornSounds.PISTOL_SHOT, PistolItem.SOUNDS.shot());
    org.junit.jupiter.api.Assertions.assertEquals(
        48.0F, PistolItem.SOUNDS.shot().getDistanceToTravel(1.0F));
    assertSame(NightbornSounds.HAND_CROSSBOW_INTERRUPT, PistolItem.SOUNDS.interrupt());
  }

  @Test
  @DisplayName("the musketoon's report carries further than the pistol's, to 64 blocks")
  void musketoonCarriesFurther() {
    assertSame(NightbornSounds.MUSKETOON_SHOT, MusketoonItem.SOUNDS.shot());
    org.junit.jupiter.api.Assertions.assertEquals(
        64.0F, MusketoonItem.SOUNDS.shot().getDistanceToTravel(1.0F));
    assertSame(NightbornSounds.GUN_POWDER, MusketoonItem.SOUNDS.powder());
  }
}
