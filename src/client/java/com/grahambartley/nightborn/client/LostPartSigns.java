package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.LostPart;
import com.grahambartley.nightborn.dismember.RegrowRules;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class LostPartSigns {

  static final String SIGN = "nightborn.lost_part.sign.";
  static final String REGROWING = "nightborn.lost_part.regrowing";

  private LostPartSigns() {}

  public static Identifier sprite(final BodyPart part) {
    return Identifier.of(Nightborn.MOD_ID, "hud/lost_" + part.asString());
  }

  public static Text text(final BodyPart part, final LostPart lost, final double healingSpeed) {
    final Text name = Text.translatable(SIGN + part.asString());
    return lost.regrow()
        .<Text>map(
            regrow ->
                Text.translatable(
                    REGROWING, name, clock(RegrowRules.secondsLeft(regrow, healingSpeed))))
        .orElse(name);
  }

  static String clock(final int seconds) {
    return String.format("%d:%02d", seconds / 60, seconds % 60);
  }
}
