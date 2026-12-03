package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DrainHissTest {

  @ParameterizedTest(name = "slim={0} -> {1}")
  @CsvSource({"true, entity.vampire.female.hiss", "false, entity.vampire.male.hiss"})
  @DisplayName("a slim skin hisses with the female voice, a wide one with the male")
  void hissVoice(final boolean slim, final String path) {
    assertEquals(path, DrainHiss.of(slim).getId().getPath());
  }
}
