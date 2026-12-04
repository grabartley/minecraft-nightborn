package com.grahambartley.nightborn.speech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class SpeechTest {

  private static final Path SPEECH = Path.of("src/main/resources/data/nightborn/nightborn/speech");

  @ParameterizedTest(name = "{0} says {1}")
  @CsvSource({
    "Grand Inquisitor, nightborn.inquisitor.summoner.1",
    "Edda, nightborn.speech.familiar.mood.content.2",
    "Marrow, nightborn.speech.ghost.full.1"
  })
  @DisplayName("a spoken line is the vanilla chat line: the speaker's name, then what they say")
  void line(final String speaker, final String said) {
    final Text name = Text.literal(speaker);
    final Text words = Text.translatable(said);
    final TranslatableTextContent line =
        (TranslatableTextContent) Speech.line(name, words).getContent();
    assertEquals("chat.type.text", line.getKey());
    assertEquals(name, line.getArgs()[0]);
    assertEquals(words, line.getArgs()[1]);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("named")
  @DisplayName("every group of lines the code names has a speech file")
  void named(final String path) {
    assertTrue(Files.exists(SPEECH.resolve(path + ".json")), path);
  }

  static Stream<String> named() throws IOException {
    final Pattern named = Pattern.compile("Speech\\.lines\\(\"([a-z_/]+)\"\\)");
    try (Stream<Path> sources = Files.walk(Path.of("src/main/java"))) {
      final List<String> found = new ArrayList<>();
      for (final Path source : sources.filter(file -> file.toString().endsWith(".java")).toList()) {
        named.matcher(Files.readString(source)).results().forEach(hit -> found.add(hit.group(1)));
      }
      return found.stream().distinct().sorted();
    }
  }

  @ParameterizedTest(name = "{0} -> nightborn:{0}")
  @CsvSource({"familiar/mood/devoted", "cleric/begun", "guest/not_full"})
  @DisplayName("a group of lines is named in the mod's own namespace")
  void lines(final String path) {
    assertEquals(Identifier.of("nightborn", path), Speech.lines(path));
  }
}
