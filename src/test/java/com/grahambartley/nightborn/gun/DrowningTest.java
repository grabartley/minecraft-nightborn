package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DrowningTest {

  @ParameterizedTest(name = "loaded {0}, under water {1}: {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("only a loaded gun fully under water loses its load")
  void loses(final boolean loaded, final boolean submerged, final boolean loses) {
    assertEquals(loses, Drowning.loses(loaded, submerged));
  }

  @ParameterizedTest(name = "steps {0}, under water {1}: steps {2}, ball kept {3}")
  @CsvSource({"3, true, 0, false", "3, false, 3, true", "2, true, 2, true"})
  @DisplayName("a soaked gun keeps its powder and fouling but loses a rammed ball")
  void soak(final int steps, final boolean submerged, final int keptSteps, final boolean ball) {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    GunComponents.set(gun, new GunState(12, new ItemStack(GunItems.IRON_BALL), steps, 4, 2));
    Drowning.soak(gun, submerged);
    final GunState after = GunComponents.state(gun);
    assertEquals(keptSteps, after.steps());
    assertEquals(ball, !after.round().isEmpty());
    assertEquals(12, after.powder());
    assertEquals(4, after.fouling());
  }
}
