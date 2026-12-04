package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class GuestSpeechTest {

  private static final Path SPEECH = Path.of("src/main/resources/data/nightborn/nightborn/speech");

  private static final Map<GuestSpeech.Offer, Optional<Identifier>> WELCOME =
      Map.of(
          GuestSpeech.Offer.NOTHING, Optional.of(Identifier.of("nightborn", "guest/would_come")),
          GuestSpeech.Offer.EMPTY_CHALICE,
              Optional.of(Identifier.of("nightborn", "guest/not_full")),
          GuestSpeech.Offer.FULL_CHALICE, Optional.empty());

  static Stream<Arguments> pairs() {
    return Arrays.stream(HouseRules.Invite.values())
        .flatMap(
            verdict ->
                Arrays.stream(GuestSpeech.Offer.values())
                    .map(offer -> Arguments.of(verdict, offer)));
  }

  @ParameterizedTest(name = "{0} with {1}")
  @MethodSource("pairs")
  @DisplayName(
      "a vampire gives the same reason with or without a chalice, and says nothing when it comes")
  void of(final HouseRules.Invite verdict, final GuestSpeech.Offer offer) {
    final Optional<Identifier> expected =
        verdict == HouseRules.Invite.WELCOME
            ? WELCOME.get(offer)
            : Optional.of(
                Identifier.of("nightborn", "guest/" + verdict.name().toLowerCase(Locale.ROOT)));
    final Optional<Identifier> said = GuestSpeech.of(verdict, offer);
    assertEquals(expected, said);
    said.ifPresent(
        id -> assertTrue(Files.exists(SPEECH.resolve(id.getPath() + ".json")), id.toString()));
  }
}
