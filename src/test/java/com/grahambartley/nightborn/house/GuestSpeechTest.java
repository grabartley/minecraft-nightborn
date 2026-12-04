package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuestSpeechTest {

  private static final Path SPEECH = Path.of("src/main/resources/data/nightborn/nightborn/speech");

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
    "WELCOME, ",
    "NOT_LORD, nightborn:guest/not_lord",
    "NOT_VAMPIRE, nightborn:guest/not_vampire",
    "NOT_YOUNGER, nightborn:guest/not_younger",
    "FULL, nightborn:guest/full",
    "ALREADY_MEMBER, nightborn:guest/already_member",
    "HEAD, nightborn:guest/head",
    "LEADS_HOUSE, nightborn:guest/leads_house",
    "FAR_AWAY, nightborn:guest/far_away"
  })
  @DisplayName("a vampire answers every refusal in its own words, and says nothing when it comes")
  void of(final HouseRules.Invite verdict, final String lines) {
    final Optional<Identifier> said = GuestSpeech.of(verdict);
    assertEquals(Optional.ofNullable(lines).map(Identifier::of), said);
    said.ifPresent(id -> assertTrue(Files.exists(SPEECH.resolve(id.getPath() + ".json")), lines));
  }

  @Test
  @DisplayName("an empty chalice has its own answer")
  void notFull() {
    assertTrue(Files.exists(SPEECH.resolve(GuestSpeech.NOT_FULL.getPath() + ".json")));
  }
}
