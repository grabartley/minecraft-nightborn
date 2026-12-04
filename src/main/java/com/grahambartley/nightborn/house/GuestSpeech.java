package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.speech.Speech;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.util.Identifier;

public final class GuestSpeech {

  private static final Identifier NOT_FULL = Speech.lines("guest/not_full");
  private static final Identifier WOULD_COME = Speech.lines("guest/would_come");

  public enum Offer {
    NOTHING,
    EMPTY_CHALICE,
    FULL_CHALICE
  }

  private GuestSpeech() {}

  public static Optional<Identifier> of(final HouseRules.Invite verdict, final Offer offer) {
    if (verdict != HouseRules.Invite.WELCOME) {
      return Optional.of(Speech.lines("guest/" + verdict.name().toLowerCase(Locale.ROOT)));
    }
    return switch (offer) {
      case NOTHING -> Optional.of(WOULD_COME);
      case EMPTY_CHALICE -> Optional.of(NOT_FULL);
      case FULL_CHALICE -> Optional.empty();
    };
  }
}
