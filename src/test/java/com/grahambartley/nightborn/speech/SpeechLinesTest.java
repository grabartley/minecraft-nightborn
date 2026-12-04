package com.grahambartley.nightborn.speech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpeechLinesTest {

  private static final SpeechLines THREE = new SpeechLines(List.of("a.1", "a.2", "a.3"));

  @ParameterizedTest(name = "roll {0} -> {1}")
  @CsvSource({"0, a.1", "1, a.2", "2, a.3", "3, a.1", "7, a.2", "-1, a.3", "2147483647, a.2"})
  @DisplayName("any roll picks one of the lines, wrapping round the list")
  void key(final int roll, final String expected) {
    assertEquals(expected, THREE.key(roll));
  }

  @ParameterizedTest(name = "roll {0} with {1}")
  @CsvSource({"0, 3", "4, the Crypt"})
  @DisplayName("the picked line carries what fills its blanks")
  void pick(final int roll, final String filler) {
    final Text picked = THREE.pick(roll, filler);
    final TranslatableTextContent content = (TranslatableTextContent) picked.getContent();
    assertEquals(THREE.key(roll), content.getKey());
    assertEquals(filler, content.getArgs()[0]);
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {"{\"lines\": [\"x.1\"]}|1", "{\"lines\": [\"x.1\", \"x.2\"]}|2"})
  @DisplayName("a speech file lists its lines")
  void decodes(final String json, final int count) {
    final SpeechLines read =
        SpeechLines.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .getOrThrow(IllegalStateException::new);
    assertEquals(count, read.lines().size());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {"{\"lines\": []}", "{}"})
  @DisplayName("a speech file with no lines is refused")
  void refusesEmpty(final String json) {
    assertTrue(
        SpeechLines.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .error()
            .isPresent());
  }

  @Test
  @DisplayName("lines cannot be built empty")
  void neverEmpty() {
    assertThrows(IllegalArgumentException.class, () -> new SpeechLines(List.of()));
  }
}
