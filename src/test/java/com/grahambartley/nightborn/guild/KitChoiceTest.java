package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KitChoiceTest {

  private static Identifier id(final String path) {
    return Identifier.of("nightborn", path);
  }

  private static Optional<Identifier> maybe(final String path) {
    return path.isEmpty() ? Optional.empty() : Optional.of(id(path));
  }

  private static HunterKit kit(final String path) {
    return new HunterKit(
        maybe(path),
        id("hunting_knife"),
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        0,
        0.0,
        0.0);
  }

  private static final Map<Identifier, HunterKit> KITS =
      Map.of(
          id("slayer"), kit("slayer"),
          id("seeker"), kit("seeker"),
          id("master"), kit(""));

  @ParameterizedTest(name = "wanted {0}, first path {1}, master {2}: {3}")
  @CsvSource({
    "'', slayer, false, slayer",
    "'', seeker, false, seeker",
    "'', faithful, false, ''",
    "'', '', false, ''",
    "'', slayer, true, master",
    "seeker, slayer, true, master",
    "seeker, slayer, false, seeker",
    "stake, slayer, false, slayer"
  })
  @DisplayName("a Master takes the Master's kit, then a raid's kit wins, then the first path's")
  void choosesTheKit(
      final String wanted, final String firstPath, final boolean master, final String kit) {
    assertEquals(
        maybe(kit),
        KitChoice.choose(KITS, maybe(wanted), maybe(firstPath), master, Optional.of(id("master"))));
  }

  @ParameterizedTest(name = "wanted {0}: leans {1}")
  @CsvSource({"slayer, slayer", "master, ''", "'', ''", "stake, ''"})
  @DisplayName("a wanted kit fixes the first path to its own")
  void leansTheFirstPath(final String wanted, final String path) {
    assertEquals(
        path.isEmpty() ? List.of() : List.of(Map.of(id(path), 1)),
        KitChoice.leanings(KITS, maybe(wanted)));
  }
}
