package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CountedSmithingRecipeTest {

  @ParameterizedTest(name = "holding {0}, needing {1}: {2}")
  @CsvSource({"3, 3, true", "5, 3, true", "2, 3, false", "1, 1, true", "0, 1, false"})
  @DisplayName("the table shows a result only when the addition slot holds enough")
  void enough(final int held, final int needed, final boolean enough) {
    assertEquals(enough, CountedSmithingRecipe.enough(held, needed));
  }

  @ParameterizedTest(name = "needing {0}: {1} more than the table takes")
  @CsvSource({"1, 0", "3, 2", "8, 7"})
  @DisplayName("taking the result takes the rest of the additions the table does not")
  void extraTaken(final int needed, final int extra) {
    assertEquals(extra, CountedSmithingRecipe.extraTaken(needed));
  }
}
