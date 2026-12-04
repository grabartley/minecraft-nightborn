package com.grahambartley.nightborn.ward;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BurningHandsTest {

  private static final Path TAG =
      Path.of("src/main/resources/data/nightborn/tags/item/burns_vampire_hands.json");

  @ParameterizedTest(name = "tagged {0}, coated {1}, holy water {2}: burns {3}")
  @CsvSource({
    "true, false, false, true",
    "false, true, false, true",
    "false, false, true, true",
    "false, false, false, false"
  })
  @DisplayName("silver, a coating, a blessing or holy water burns a vampire's hand")
  void burnsOnAnyMark(
      final boolean tagged, final boolean coated, final boolean holyWater, final boolean burns) {
    assertEquals(burns, BurningHands.burns(tagged, coated, holyWater));
  }

  @ParameterizedTest(name = "{0}: in the tag {1}")
  @CsvSource({
    "nightborn:silver_sword, true",
    "nightborn:silver_axe, true",
    "nightborn:silver_stake, true",
    "nightborn:ashen_silver_sword, true",
    "nightborn:ashen_silver_axe, true",
    "nightborn:ashen_silver_stake, true",
    "nightborn:silver_bolt, true",
    "#nightborn:crucifixes, true",
    "nightborn:wooden_stake, false",
    "nightborn:hunting_knife, false"
  })
  @DisplayName("the tag holds silver and crucifixes, not wood or iron")
  void tagHoldsSilverNotWood(final String entry, final boolean listed) throws IOException {
    final List<String> values =
        JsonParser.parseString(Files.readString(TAG))
            .getAsJsonObject()
            .getAsJsonArray("values")
            .asList()
            .stream()
            .map(value -> value.getAsString())
            .toList();
    assertEquals(listed, values.contains(entry));
  }
}
