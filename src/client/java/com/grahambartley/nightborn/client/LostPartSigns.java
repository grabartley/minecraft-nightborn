package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.LostPart;
import com.grahambartley.nightborn.dismember.RegrowRules;
import java.util.Locale;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class LostPartSigns {

  static final String SIGN = "nightborn.lost_part.sign.";
  static final String REGROWING = "nightborn.lost_part.regrowing";
  static final String HALTED = "nightborn.lost_part.halted";

  private LostPartSigns() {}

  public static Identifier sprite(final BodyPart part) {
    return Identifier.of(Nightborn.MOD_ID, "hud/lost_" + part.asString());
  }

  public static Text text(
      final BodyPart part,
      final LostPart lost,
      final boolean vampire,
      final boolean mends,
      final double healingSpeed) {
    final Text name = Text.translatable(SIGN + part.asString());
    if (!vampire || lost.regrow().isEmpty()) {
      return name;
    }
    if (!mends) {
      return Text.translatable(HALTED, name);
    }
    return Text.translatable(
        REGROWING, name, clock(RegrowRules.secondsLeft(lost.regrow().get(), healingSpeed)));
  }

  static String clock(final int seconds) {
    return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
  }
}
