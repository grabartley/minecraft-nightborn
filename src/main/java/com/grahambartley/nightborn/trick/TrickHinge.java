package com.grahambartley.nightborn.trick;

import java.util.Optional;
import software.bernie.geckolib.animation.RawAnimation;

public final class TrickHinge {

  static final String SHORT_CLIP = "short";
  static final String LONG_CLIP = "long";
  static final String OPEN_CLIP = "open";
  static final String CLOSE_CLIP = "close";

  public static final RawAnimation SHORT = RawAnimation.begin().thenLoop(SHORT_CLIP);
  public static final RawAnimation LONG = RawAnimation.begin().thenLoop(LONG_CLIP);
  public static final RawAnimation OPENING =
      RawAnimation.begin().thenPlay(OPEN_CLIP).thenLoop(LONG_CLIP);
  public static final RawAnimation CLOSING =
      RawAnimation.begin().thenPlay(CLOSE_CLIP).thenLoop(SHORT_CLIP);

  private TrickHinge() {}

  public static RawAnimation next(
      final RawAnimation current, final TrickForm form, final Optional<TrickForm> changing) {
    if (changing.isPresent()) {
      return changing.get() == TrickForm.LONG ? OPENING : CLOSING;
    }
    if (current == OPENING && form == TrickForm.LONG
        || current == CLOSING && form == TrickForm.SHORT) {
      return current;
    }
    return form == TrickForm.LONG ? LONG : SHORT;
  }
}
