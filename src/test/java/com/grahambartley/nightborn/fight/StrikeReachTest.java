package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.OptionalDouble;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.mob.MobEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class StrikeReachTest {

  @ParameterizedTest(name = "reach {0}, squared distance {1}, vanilla says {2} -> {3}")
  @CsvSource({
    "3.0, 0.0, false, true",
    "3.0, 4.84, false, true",
    "3.0, 8.99, false, true",
    "3.0, 9.0, true, false",
    "3.0, 16.0, true, false",
    "3.5, 12.0, false, true",
    "2.25, 6.0, true, false",
    "0.0, 0.0, true, false"
  })
  @DisplayName("a mob with a player's reach strikes a body nearer its eyes than that reach")
  void strikesByReach(
      final double reach, final double squaredDistance, final boolean natural, final boolean want) {
    assertEquals(want, StrikeReach.strikes(OptionalDouble.of(reach), squaredDistance, natural));
  }

  @ParameterizedTest(name = "squared distance {0}, vanilla says {1}")
  @CsvSource({"0.5, true", "0.5, false", "6.25, false", "6.25, true"})
  @DisplayName("a mob without a player's reach keeps vanilla's answer")
  void otherMobsKeepVanilla(final double squaredDistance, final boolean natural) {
    assertEquals(natural, StrikeReach.strikes(OptionalDouble.empty(), squaredDistance, natural));
  }

  @Test
  @DisplayName("a mob given a player's reach carries it at a player's default")
  void addTo() {
    final DefaultAttributeContainer container =
        StrikeReach.addTo(MobEntity.createMobAttributes()).build();
    assertTrue(container.has(StrikeReach.REACH));
    assertEquals(3.0, container.getBaseValue(StrikeReach.REACH), 0.0001);
    assertFalse(MobEntity.createMobAttributes().build().has(StrikeReach.REACH));
  }
}
