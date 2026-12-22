package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PowerKindsTest {

  private static final List<Integer> RUNG = new ArrayList<>();

  private record Bell(int tolls) implements PowerKind {

    static final Codec<Bell> CODEC =
        Codec.intRange(1, 12).fieldOf("tolls").xmap(Bell::new, Bell::tolls).codec();

    @Override
    public PowerAim aim(final PowerAttempt attempt) {
      return PowerAim.ready(() -> RUNG.add(tolls));
    }
  }

  @BeforeAll
  static void register() {
    PowerKinds.register("test_bell", Bell.class, Bell.CODEC);
  }

  @ParameterizedTest(name = "{0} tolls")
  @ValueSource(ints = {1, 12})
  @DisplayName("a kind of power registered from outside is read, written and cast like any other")
  void outsideKind(final int tolls) {
    RUNG.clear();
    final String json =
        "{\"blood\":0,\"cooldown_ticks\":0,\"test_bell\":{\"tolls\":" + tolls + "}}";
    final SkillPower power =
        SkillPower.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(List.of(new Bell(tolls)), power.kinds());
    assertEquals(
        JsonParser.parseString("{\"tolls\":" + tolls + "}"),
        SkillPower.CODEC
            .encodeStart(JsonOps.INSTANCE, power)
            .getOrThrow()
            .getAsJsonObject()
            .get("test_bell"));
    PowerAim.all(power.kinds().stream().map(kind -> kind.aim(null)).toList()).cast().run();
    assertEquals(List.of(tolls), RUNG);
  }

  @ParameterizedTest(name = "{0}: loads {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"tolls\":3} | true",
        "{\"tolls\":13} | false",
        "{} | false",
        "3 | false",
        "null | true"
      })
  @DisplayName("a block with bad data stops the power loading, and an empty one is left out")
  void badData(final String block, final boolean loads) {
    assertEquals(
        loads,
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":0,\"cooldown_ticks\":0,\"test_bell\":" + block + "}"))
            .isSuccess());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"test_bell", "test_other_bell"})
  @DisplayName("a block name or a kind registers once only")
  void registersOnce(final String name) {
    assertThrows(
        IllegalArgumentException.class, () -> PowerKinds.register(name, Bell.class, Bell.CODEC));
  }
}
