package com.grahambartley.nightborn.faith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.skill.SkillPower;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class FaithPowersTest {

  @ParameterizedTest(name = "{0}: loads {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "\"prayer\":{\"radius\":6,\"health\":6} | true",
        "\"rebuke\":{\"range\":8,\"arc_degrees\":90,\"push\":1.5,\"silence_ticks\":40} | true",
        "\"blessing\":{\"range\":8,\"duration_ticks\":1200} | true",
        "\"blood_fire\":{\"health_cost\":4,\"duration_ticks\":1800,\"damage\":3,\"burn_ticks\":100} | true",
        "\"rebuke\":{\"range\":8,\"arc_degrees\":90,\"push\":1.5,\"silence_ticks\":40},\"prayer\":{\"radius\":6,\"health\":6} | false",
        "\"blessing\":{\"range\":8,\"duration_ticks\":1200},\"blood_fire\":{\"health_cost\":4,\"duration_ticks\":1800,\"damage\":3,\"burn_ticks\":100} | false"
      })
  @DisplayName("a power does one act of faith only")
  void oneOnly(final String blocks, final boolean loads) {
    assertEquals(
        loads,
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString("{\"blood\":0,\"cooldown_ticks\":0," + blocks + "}"))
            .isSuccess());
  }
}
