package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.moment.MomentStance;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MasterStanceTest {

  static final MomentStance.Place PLACE =
      new MomentStance.Place(new Vec3d(1.0, 64.0, 2.0), 0.0F, 180.0F);

  @ParameterizedTest(name = "{0} ticks to walk, {1} blocks squared away, asked {2} times: held {3}")
  @CsvSource({
    "30, 4.0, 1, false",
    "30, 4.0, 29, false",
    "30, 4.0, 30, true",
    "30, 0.0, 1, true",
    "30, 0.01, 1, true",
    "30, 0.02, 1, false",
    "0, 4.0, 1, true"
  })
  @DisplayName("a Guild Master is held at his place once he reaches it or his time to walk is up")
  void held(final int walk, final double distanceSq, final int asked, final boolean held) {
    final MasterStance stance = new MasterStance();
    stance.take(PLACE, walk);
    boolean last = false;
    for (int i = 0; i < asked; i++) {
      last = stance.held(spot -> distanceSq).isPresent();
    }
    assertEquals(held, last);
    assertTrue(stance.taken());
  }

  @ParameterizedTest(name = "taken first: {0}")
  @CsvSource({"true", "false"})
  @DisplayName("with no stance, or after leaving it, he is held nowhere")
  void leave(final boolean takenFirst) {
    final MasterStance stance = new MasterStance();
    if (takenFirst) {
      stance.take(PLACE, 0);
      stance.leave();
    }
    assertFalse(stance.taken());
    assertTrue(stance.held(spot -> 0.0).isEmpty());
  }
}
