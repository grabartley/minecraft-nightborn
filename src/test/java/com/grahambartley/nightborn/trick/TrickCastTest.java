package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TrickCastTest {

  static final Path SOUNDS = Path.of("src/main/resources/assets/nightborn/sounds.json");

  static TrickCast shipped(final String item) throws IOException {
    return TrickFormsTest.shipped(item).cast().orElseThrow();
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"silver_chain", "ashen_silver_chain"})
  @DisplayName(
      "every chain grade casts with the veteran's numbers: wind-up 20, cooldown 300, 12 blocks, held 60")
  void numbers(final String item) throws IOException {
    final TrickCast cast = shipped(item);
    assertEquals(20, cast.windupTicks());
    assertEquals(300, cast.cooldownTicks());
    assertEquals(12.0, cast.reach());
    assertEquals(60, cast.holdTicks());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"silver_chain", "ashen_silver_chain"})
  @DisplayName("every sound a cast plays is a defined sound event")
  void sounds(final String item) throws IOException {
    final TrickCast cast = shipped(item);
    final JsonObject sounds = JsonParser.parseString(Files.readString(SOUNDS)).getAsJsonObject();
    for (final var id :
        List.of(cast.windupSound(), cast.releaseSound(), cast.biteSound(), cast.dragSound())) {
      assertEquals("nightborn", id.getNamespace());
      assertTrue(sounds.has(id.getPath()), () -> id + " is not in sounds.json");
    }
  }
}
