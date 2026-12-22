package com.grahambartley.nightborn.ward;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WardTagsTest {

  private static final Path TAGS = Path.of("src/main/resources/data/nightborn/tags");

  @ParameterizedTest(name = "{0}: in the tag {1}")
  @CsvSource({
    "#minecraft:planks, true",
    "#minecraft:logs, true",
    "minecraft:gold_block, true",
    "minecraft:stone, false"
  })
  @DisplayName("a crucifix shape is built from planks, logs or gold, not stone")
  void crucifixMaterials(final String entry, final boolean listed) throws IOException {
    assertEquals(listed, entries("block/crucifix_materials.json").contains(entry));
  }

  private static List<String> entries(final String tag) throws IOException {
    return JsonParser.parseString(Files.readString(TAGS.resolve(tag)))
        .getAsJsonObject()
        .getAsJsonArray("values")
        .asList()
        .stream()
        .filter(JsonElement::isJsonPrimitive)
        .map(JsonElement::getAsString)
        .toList();
  }
}
