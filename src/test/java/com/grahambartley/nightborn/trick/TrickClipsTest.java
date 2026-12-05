package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.mob.ShippedClips;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class TrickClipsTest {

  @ParameterizedTest(name = "to {0}, strike {1}, right {2}: {3}")
  @CsvSource({
    "LONG, false, true, saw_blade_open_right",
    "SHORT, false, true, saw_blade_close_right",
    "LONG, true, false, saw_blade_strike_open_left",
    "SHORT, true, true, saw_blade_strike_close_right"
  })
  @DisplayName("a change plays open or close, as a strike when it is one, on the weapon arm")
  void change(final TrickForm to, final boolean strike, final boolean right, final String clip) {
    assertEquals(clip, TrickClips.change("saw_blade", to, strike, right));
  }

  @ParameterizedTest(name = "{0}, right {1}: {2}")
  @CsvSource({
    "SHORT, true, saw_blade_short_strike_right",
    "LONG, true, saw_blade_long_sweep_right",
    "SHORT, false, saw_blade_short_strike_left",
    "LONG, false, saw_blade_long_sweep_left"
  })
  @DisplayName("a swing plays the form's own blow")
  void swing(final TrickForm form, final boolean right, final String clip) {
    assertEquals(clip, TrickClips.swing("saw_blade", form, right));
  }

  @ParameterizedTest(name = "{0} rig, {1} weapon")
  @MethodSource("rigsAndWeapons")
  @DisplayName("every clip a trick weapon can ask for ships on every rig that can hold it")
  void shipped(final String rig, final String clips) {
    final Set<String> shipped = ShippedClips.of(rig);
    final List<String> missing = new ArrayList<>();
    for (final TrickForm form : TrickForm.values()) {
      for (final boolean right : new boolean[] {true, false}) {
        missing.add(TrickClips.swing(clips, form, right));
        missing.add(TrickClips.change(clips, form, false, right));
        missing.add(TrickClips.change(clips, form, true, right));
      }
    }
    missing.removeIf(shipped::contains);
    assertTrue(missing.isEmpty(), () -> rig + " lacks " + missing);
  }

  static Stream<Arguments> rigsAndWeapons() throws IOException {
    final List<String> clips;
    try (Stream<Path> files =
        Files.list(Path.of("src/main/resources/data/nightborn/nightborn/hunter_weapon"))) {
      clips =
          files
              .map(TrickClipsTest::forms)
              .filter(forms -> forms != null)
              .map(forms -> forms.get("clips").getAsString())
              .distinct()
              .toList();
    }
    assertFalse(clips.isEmpty());
    return Stream.of("vampire", "hunter", "grand_inquisitor")
        .flatMap(rig -> clips.stream().map(weapon -> Arguments.of(rig, weapon)));
  }

  private static JsonObject forms(final Path file) {
    try {
      return JsonParser.parseString(Files.readString(file))
          .getAsJsonObject()
          .getAsJsonObject("forms");
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
