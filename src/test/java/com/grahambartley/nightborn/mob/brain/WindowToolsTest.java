package com.grahambartley.nightborn.mob.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.skill.PowerUse;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WindowToolsTest {

  private static PowerChoice.Option option(final String id, final String verdict) {
    return PowerChoice.Option.action(
        ActionReadiness.of(
            ChoiceFixtures.id(id), PowerUse.Verdict.valueOf(verdict) == PowerUse.Verdict.READY, 0),
        new MobAction(List.of(), id.startsWith("opens")));
  }

  @ParameterizedTest(name = "{0} {1}: ready {2}")
  @CsvSource({
    "opens_shot, READY, true",
    "opens_shot, COOLING, false",
    "plain_swing, READY, false",
    "plain_swing, COOLING, false"
  })
  @DisplayName("a window tool is ready only when one that opens a window can be used now")
  void ready(final String id, final String verdict, final boolean ready) {
    assertEquals(
        ready,
        WindowTools.ready(
            List.of(option(id, verdict)), each -> each.id().getPath().startsWith("opens")));
  }

  @ParameterizedTest(name = "running {0}: ready {1}")
  @CsvSource({"false, true", "true, false"})
  @DisplayName("a window tool already running is not counted again")
  void running(final boolean running, final boolean ready) {
    assertEquals(
        ready,
        WindowTools.ready(
            List.of(ChoiceFixtures.shipped("slayer/riposte", running)), each -> true));
  }

  @Test
  @DisplayName("with nothing to hand no window tool is ready")
  void empty() {
    assertEquals(false, WindowTools.ready(List.of(), each -> true));
  }
}
