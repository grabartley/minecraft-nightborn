package com.grahambartley.nightborn.seeker;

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
class SeekerPowersTest {

  @ParameterizedTest(name = "{0}: loads {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "\"read_scene\":{\"range\":8,\"kill_radius\":4,\"fresh_ticks\":24000} | true",
        "\"mark_quarry\":{\"range\":24,\"duration_ticks\":1200,\"colour\":1} | true",
        "\"true_sight\":{\"range\":24,\"duration_ticks\":120,\"colour\":1} | true",
        "\"revelation\":{\"range\":48,\"share_range\":16,\"duration_ticks\":400,\"colour\":1} | true",
        "\"true_sight\":{\"range\":24,\"duration_ticks\":120,\"colour\":1},\"revelation\":{\"range\":48,\"share_range\":16,\"duration_ticks\":400,\"colour\":1} | false",
        "\"read_scene\":{\"range\":8,\"kill_radius\":4,\"fresh_ticks\":24000},\"mark_quarry\":{\"range\":24,\"duration_ticks\":1200,\"colour\":1} | false"
      })
  @DisplayName("a power reads a scene, marks, sees or reveals, one only")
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
