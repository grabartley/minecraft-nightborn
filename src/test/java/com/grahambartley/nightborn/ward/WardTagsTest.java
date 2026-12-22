package com.grahambartley.nightborn.ward;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WardTagsTest {

  private static final Path TAGS = Path.of("src/main/resources/data/nightborn/tags");

  @Test
  @DisplayName("a crucifix shape is built from planks, logs, gold or silver and nothing else")
  void crucifixMaterials() throws IOException {
    assertEquals(
        List.of(
            "#minecraft:planks",
            "#minecraft:logs",
            "minecraft:gold_block",
            "#c:storage_blocks/silver"),
        entries("block/crucifix_materials.json"));
  }

  private static List<String> entries(final String tag) throws IOException {
    return JsonParser.parseString(Files.readString(TAGS.resolve(tag)))
        .getAsJsonObject()
        .getAsJsonArray("values")
        .asList()
        .stream()
        .map(entry -> entry.isJsonObject() ? entry.getAsJsonObject().get("id") : entry)
        .map(JsonElement::getAsString)
        .toList();
  }
}
