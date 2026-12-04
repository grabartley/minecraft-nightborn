package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuestSpeechTest {

  private static final Path SPEECH = Path.of("src/main/resources/data/nightborn/nightborn/speech");

  @ParameterizedTest(name = "{0} with {1} -> {2}")
  @CsvSource({
    "WELCOME, NOTHING, nightborn:guest/would_come",
    "WELCOME, EMPTY_CHALICE, nightborn:guest/not_full",
    "WELCOME, FULL_CHALICE, ",
    "NOT_LORD, NOTHING, nightborn:guest/not_lord",
    "NOT_LORD, FULL_CHALICE, nightborn:guest/not_lord",
    "NOT_VAMPIRE, NOTHING, nightborn:guest/not_vampire",
    "NOT_YOUNGER, NOTHING, nightborn:guest/not_younger",
    "NOT_YOUNGER, EMPTY_CHALICE, nightborn:guest/not_younger",
    "NOT_YOUNGER, FULL_CHALICE, nightborn:guest/not_younger",
    "FULL, NOTHING, nightborn:guest/full",
    "FULL, FULL_CHALICE, nightborn:guest/full",
    "ALREADY_MEMBER, NOTHING, nightborn:guest/already_member",
    "HEAD, NOTHING, nightborn:guest/head",
    "HEAD, EMPTY_CHALICE, nightborn:guest/head",
    "HEAD, FULL_CHALICE, nightborn:guest/head",
    "LEADS_HOUSE, FULL_CHALICE, nightborn:guest/leads_house",
    "FAR_AWAY, NOTHING, nightborn:guest/far_away",
    "FAR_AWAY, FULL_CHALICE, nightborn:guest/far_away"
  })
  @DisplayName(
      "a vampire gives the same reason with or without a chalice, and says nothing when it comes")
  void of(final HouseRules.Invite verdict, final GuestSpeech.Offer offer, final String lines) {
    final Optional<Identifier> said = GuestSpeech.of(verdict, offer);
    assertEquals(Optional.ofNullable(lines).map(Identifier::of), said);
    said.ifPresent(id -> assertTrue(Files.exists(SPEECH.resolve(id.getPath() + ".json")), lines));
  }
}
