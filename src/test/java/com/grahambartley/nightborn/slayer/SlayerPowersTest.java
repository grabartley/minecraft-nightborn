package com.grahambartley.nightborn.slayer;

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
class SlayerPowersTest {

  @ParameterizedTest(name = "{0}: loads {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "\"riposte\":{\"guard_ticks\":10,\"reach\":2.5,\"charge_ticks\":10,\"push\":3,\"stagger_ticks\":40} | true",
        "\"stake_throw\":{\"range\":20,\"speed\":2,\"damage\":4,\"stagger_ticks\":20,\"damage_type\":\"nightborn:thrown_stake\"} | true",
        "\"quick_shot\":{\"speed\":3.15,\"divergence\":1} | true",
        "\"riposte\":{\"guard_ticks\":10,\"reach\":2.5,\"charge_ticks\":10,\"push\":3,\"stagger_ticks\":40},\"quick_shot\":{\"speed\":3.15,\"divergence\":1} | false",
        "\"stake_throw\":{\"range\":20,\"speed\":2,\"damage\":4,\"stagger_ticks\":20,\"damage_type\":\"nightborn:thrown_stake\"},\"quick_shot\":{\"speed\":3.15,\"divergence\":1} | false"
      })
  @DisplayName("a power guards, throws a stake or fires a crossbow, one only")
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
