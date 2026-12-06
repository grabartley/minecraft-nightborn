package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.trick.TrickForm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickClientFeaturesTest {

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"SHORT, 0.0", "LONG, 1.0"})
  @DisplayName("the long form switches the item model to its long sprite")
  void longForm(final TrickForm form, final float predicate) {
    assertEquals(predicate, TrickClientFeatures.longForm(form));
  }

  @ParameterizedTest(name = "burning {0}: {1}")
  @CsvSource({"true, 1.0", "false, 0.0"})
  @DisplayName("a lit censer switches its sprite to the glowing one")
  void lit(final boolean burning, final float predicate) {
    assertEquals(predicate, TrickClientFeatures.lit(burning));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "nightborn:censer_flail, nightborn:textures/entity/censer_flail_glowmask.png",
    "nightborn:ashen_silver_censer_flail, nightborn:textures/entity/ashen_silver_censer_flail_glowmask.png"
  })
  @DisplayName("each grade glows through its own mask")
  void glowmask(final String item, final String mask) {
    assertEquals(
        net.minecraft.util.Identifier.of(mask),
        TrickClientFeatures.glowmask(net.minecraft.util.Identifier.of(item)));
  }
}
