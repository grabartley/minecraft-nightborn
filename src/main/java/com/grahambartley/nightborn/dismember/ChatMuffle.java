package com.grahambartley.nightborn.dismember;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ChatMuffle {

  static final String SOUND = "mmhmmh";
  static final String SILENCE = "...";

  private ChatMuffle() {}

  public static String of(final String message) {
    final List<String> words = new ArrayList<>();
    for (final String word : message.trim().split("\\s+")) {
      final long letters = word.codePoints().filter(Character::isLetterOrDigit).count();
      if (letters > 0) {
        words.add(SOUND.substring(0, (int) Math.min(letters, SOUND.length())));
      }
    }
    if (words.isEmpty()) {
      return SILENCE;
    }
    final String first = words.getFirst();
    words.set(0, first.substring(0, 1).toUpperCase(Locale.ROOT) + first.substring(1));
    return String.join(" ", words) + ending(message.trim());
  }

  static String ending(final String message) {
    if (message.endsWith("?")) {
      return "?";
    }
    return message.endsWith("!") ? "!" : "";
  }
}
