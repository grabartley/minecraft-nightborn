package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.speech.Speech;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.util.Identifier;

public final class GuestSpeech {

  static final Identifier NOT_FULL = Speech.lines("guest/not_full");

  private GuestSpeech() {}

  public static Optional<Identifier> of(final HouseRules.Invite verdict) {
    return verdict == HouseRules.Invite.WELCOME
        ? Optional.empty()
        : Optional.of(Speech.lines("guest/" + verdict.name().toLowerCase(Locale.ROOT)));
  }
}
