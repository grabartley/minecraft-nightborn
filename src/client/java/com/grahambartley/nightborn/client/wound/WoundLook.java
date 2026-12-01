package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.client.state.GoreLevel;
import com.grahambartley.nightborn.dismember.WoundStage;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.util.Identifier;

public enum WoundLook {
  FRESH,
  DRIED,
  CLOSED,
  BONE,
  FLESH,
  WRAPPED;

  public Identifier texture() {
    return Identifier.of(
        Nightborn.MOD_ID, "textures/entity/wound/" + name().toLowerCase(Locale.ROOT) + ".png");
  }

  public static WoundLook of(final GoreLevel gore, final WoundStage stage) {
    if (gore == GoreLevel.OFF) {
      return WRAPPED;
    }
    return switch (stage) {
      case CLOSED -> CLOSED;
      case BONE -> BONE;
      case FLESH -> FLESH;
      case FRESH -> gore == GoreLevel.REDUCED ? DRIED : FRESH;
    };
  }

  public static Optional<WoundLook> ofPiece(final GoreLevel gore) {
    return gore == GoreLevel.OFF ? Optional.empty() : Optional.of(of(gore, WoundStage.FRESH));
  }
}
