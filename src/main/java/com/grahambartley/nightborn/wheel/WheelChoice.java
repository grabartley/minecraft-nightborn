package com.grahambartley.nightborn.wheel;

import java.util.Optional;
import net.minecraft.text.Text;

public enum WheelChoice {
  ACCEPTED(null),
  UNKNOWN(null),
  GONE("nightborn.wheel.gone"),
  OUT_OF_REACH("nightborn.wheel.out_of_reach"),
  BUSY("nightborn.wheel.busy");

  private final String translationKey;

  WheelChoice(final String translationKey) {
    this.translationKey = translationKey;
  }

  public static WheelChoice of(
      final boolean shown, final boolean targetThere, final boolean alive, final boolean inReach) {
    if (!shown) {
      return UNKNOWN;
    }
    if (!targetThere || !alive) {
      return GONE;
    }
    return inReach ? ACCEPTED : OUT_OF_REACH;
  }

  public Optional<Text> line(final Text target) {
    return Optional.ofNullable(translationKey).map(key -> Text.translatable(key, target));
  }
}
