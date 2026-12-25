package com.grahambartley.nightborn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.blood.BloodQuality;
import com.grahambartley.nightborn.clothing.ClothingPiece;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.config.Setting;
import com.grahambartley.nightborn.faction.Faction;
import com.grahambartley.nightborn.name.Epithets;
import com.grahambartley.nightborn.name.NameDisplay;
import com.grahambartley.nightborn.name.NameRules;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LangAssetsTest {

  private static final Path LANG = Path.of("src/main/resources/assets/nightborn/lang");
  private static final Path ENCHANTMENTS = Path.of("src/main/resources/data/nightborn/enchantment");
  private static final Path SPEECH = Path.of("src/main/resources/data/nightborn/nightborn/speech");
  private static final Path NAME_POOLS =
      Path.of("src/main/resources/data/nightborn/nightborn/name_pool");
  private static final Pattern PLACEHOLDER = Pattern.compile("%(?:\\d+\\$)?s|%%");
  private static final Pattern BOOK_MARK = Pattern.compile("\\$\\([^)]*\\)|/[a-z]+");
  private static final Pattern EXTRA_PLURAL = Pattern.compile("(.+)\\.(?:few|many)");
  private static final String JOURNAL = "nightborn.journal.";

  static Stream<String> languages() {
    return Stream.of("de_de", "es_es", "fr_fr", "pt_br", "ru_ru", "zh_cn");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("languages")
  @DisplayName(
      "every shipped language has every English key, with the same placeholders, and may add only plural forms")
  void matchesEnglish(final String language) throws IOException {
    final JsonObject english = read("en_us");
    final JsonObject other = read(language);
    final Set<String> shared = new HashSet<>(other.keySet());
    shared.removeIf(key -> extraPlural(key, english));
    assertEquals(english.keySet(), shared);
    for (final String key : english.keySet()) {
      assertEquals(
          placeholders(english.get(key).getAsString()),
          placeholders(other.get(key).getAsString()),
          language + " " + key);
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("languages")
  @DisplayName("every shipped language keeps the keys, styles and commands a journal line names")
  void keepsJournalMarks(final String language) throws IOException {
    final JsonObject english = read("en_us");
    final JsonObject other = read(language);
    for (final String key : english.keySet()) {
      if (key.startsWith(JOURNAL) && other.has(key)) {
        assertEquals(
            marks(english.get(key).getAsString()),
            marks(other.get(key).getAsString()),
            language + " " + key);
      }
    }
  }

  @Test
  @DisplayName(
      "every setting, section, faction, blood quality, clothing piece, enchantment, naming problem, epithet and speech line has its English text")
  void englishCoversTheCode() throws IOException {
    final JsonObject english = read("en_us");
    final List<String> needed = new ArrayList<>();
    for (final Setting<?> setting : NightbornConfig.SETTINGS) {
      needed.add(setting.translationKey());
      needed.add(setting.tooltipKey());
    }
    NightbornConfig.sections().forEach(section -> needed.add("nightborn.section." + section));
    for (final Faction faction : Faction.values()) {
      needed.add("nightborn.faction." + faction.asString());
      needed.add("nightborn.faction." + faction.asString() + ".tag");
    }
    for (final BloodQuality quality : BloodQuality.values()) {
      needed.add(quality.translationKey());
    }
    for (final ClothingPiece piece : ClothingPiece.values()) {
      needed.add("item.nightborn." + piece.id());
    }
    try (Stream<Path> enchantments = Files.list(ENCHANTMENTS)) {
      enchantments.forEach(
          file ->
              needed.add(
                  "enchantment.nightborn." + file.getFileName().toString().replace(".json", "")));
    }
    needed.add(NameDisplay.WITH_EPITHET);
    for (final NameRules.Problem problem : NameRules.Problem.values()) {
      needed.add(problem.translationKey());
    }
    for (final String pool : List.of("vampire_epithets", "eldest_epithets")) {
      JsonParser.parseString(
              Files.readString(NAME_POOLS.resolve(pool + ".json"), StandardCharsets.UTF_8))
          .getAsJsonObject()
          .getAsJsonArray("names")
          .forEach(
              epithet -> {
                needed.add(Epithets.key(epithet.getAsString(), false));
                needed.add(Epithets.key(epithet.getAsString(), true));
              });
    }
    try (Stream<Path> speeches = Files.walk(SPEECH)) {
      for (final Path file : speeches.filter(Files::isRegularFile).toList()) {
        JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8))
            .getAsJsonObject()
            .getAsJsonArray("lines")
            .forEach(line -> needed.add(line.getAsString()));
      }
    }
    needed.forEach(key -> assertTrue(english.has(key), key));
  }

  private static boolean extraPlural(final String key, final JsonObject english) {
    final Matcher plural = EXTRA_PLURAL.matcher(key);
    return !english.has(key) && plural.matches() && english.has(plural.group(1) + ".other");
  }

  private static List<String> marks(final String text) {
    return BOOK_MARK.matcher(text).results().map(found -> found.group()).sorted().toList();
  }

  private static List<String> placeholders(final String text) {
    final List<String> found = new ArrayList<>();
    final Matcher matcher = PLACEHOLDER.matcher(text);
    while (matcher.find()) {
      found.add(matcher.group().replaceAll("\\d+\\$", ""));
    }
    return found;
  }

  private static JsonObject read(final String language) throws IOException {
    return JsonParser.parseString(
            Files.readString(LANG.resolve(language + ".json"), StandardCharsets.UTF_8))
        .getAsJsonObject();
  }
}
