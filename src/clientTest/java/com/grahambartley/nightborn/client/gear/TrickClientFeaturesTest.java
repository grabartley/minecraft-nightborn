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
}
