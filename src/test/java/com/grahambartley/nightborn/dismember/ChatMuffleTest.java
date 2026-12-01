package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ChatMuffleTest {

  @ParameterizedTest(name = "\"{0}\" becomes \"{1}\"")
  @CsvSource(
      delimiter = '|',
      value = {
        "help me | Mmhm mm",
        "Where is my head? | Mmhmm mm mm mmhm?",
        "  run!  | Mmh!",
        "a | M",
        "extraordinary | Mmhmmh",
        "42 | Mm",
        "?!? | ...",
        "'' | ..."
      })
  @DisplayName("each word becomes a wordless sound of about its length, keeping a question or cry")
  void muffles(final String message, final String muffled) {
    assertEquals(muffled, ChatMuffle.of(message));
  }

  @ParameterizedTest(name = "\"{0}\"")
  @ValueSource(strings = {"meet me at the old mill", "the hunter has the key", "IT IS DONE"})
  @DisplayName("no word of the message survives the muffling")
  void noWordSurvives(final String message) {
    final String muffled = ChatMuffle.of(message).toLowerCase();
    for (final String word : message.toLowerCase().split(" ")) {
      if (word.length() > 1) {
        assertFalse(muffled.contains(word), word);
      }
    }
  }
}
