package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.sound.NightbornSounds;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickSoundsTest {

  static final TrickSounds SAW =
      new TrickSounds(
          NightbornSounds.SAW_BLADE_OPEN.getId(),
          NightbornSounds.SAW_BLADE_CLOSE.getId(),
          Optional.of(NightbornSounds.SAW_BLADE_BITE.getId()));

  static Stream<Arguments> changes() {
    return Stream.of(
        Arguments.of(TrickForm.LONG, NightbornSounds.SAW_BLADE_OPEN),
        Arguments.of(TrickForm.SHORT, NightbornSounds.SAW_BLADE_CLOSE));
  }

  @ParameterizedTest(name = "to {0}")
  @MethodSource("changes")
  @DisplayName("opening and closing each play their own sound")
  void change(final TrickForm to, final SoundEvent sound) {
    assertEquals(Optional.of(sound), SAW.change(to));
  }

  static Stream<Arguments> hits() {
    return Stream.of(
        Arguments.of(Optional.of(NightbornSounds.SAW_BLADE_BITE.getId()), true),
        Arguments.of(Optional.empty(), false),
        Arguments.of(Optional.of(Identifier.of("nightborn", "no_such_sound")), false));
  }

  @ParameterizedTest(name = "{0}: plays {1}")
  @MethodSource("hits")
  @DisplayName("a hit sound plays only when it names a known sound")
  void hit(final Optional<Identifier> hit, final boolean plays) {
    assertEquals(plays, new TrickSounds(SAW.open(), SAW.close(), hit).hitSound().isPresent());
  }
}
