package com.grahambartley.nightborn.client.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RootLiftTest {

  @ParameterizedTest(name = "{0} pixels on a rig drawn at {1} -> {2} blocks")
  @CsvSource({"0, 0.9375, 0", "-4.45, 0.9375, -0.26074", "-16, 1, -1", "8, 0.5, 0.25"})
  @DisplayName("a clip's root height in pixels becomes blocks at the size the rig is drawn")
  void blocks(final double pixels, final float scale, final float blocks) {
    assertEquals(blocks, RootLift.blocks(pixels, scale), 1.0E-4F);
  }
}
