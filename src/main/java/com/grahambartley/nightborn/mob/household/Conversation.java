package com.grahambartley.nightborn.mob.household;

import java.util.ArrayList;
import java.util.List;

public final class Conversation {

  static final int FEWEST_LINES = 3;
  static final int MOST_LINES = 6;

  public enum Tone {
    TALK("talk"),
    ARGUE("argue");

    private final String clip;

    Tone(final String clip) {
      this.clip = clip;
    }

    public String clip() {
      return clip;
    }
  }

  public enum Standing {
    EQUALS,
    OPENER_LEADS,
    PARTNER_LEADS;

    public static Standing of(final boolean openerLeads, final boolean partnerLeads) {
      if (openerLeads) {
        return OPENER_LEADS;
      }
      return partnerLeads ? PARTNER_LEADS : EQUALS;
    }

    boolean leads(final boolean opener) {
      return this == (opener ? OPENER_LEADS : PARTNER_LEADS);
    }
  }

  public record Line(boolean opener, Tone tone) {}

  private Conversation() {}

  public static List<Line> lines(
      final int lengthRoll,
      final int quarrelRoll,
      final int temper,
      final int otherTemper,
      final Standing standing,
      final int rebukeChance) {
    final int count = FEWEST_LINES + Math.floorMod(lengthRoll, MOST_LINES - FEWEST_LINES + 1);
    final boolean equals = standing == Standing.EQUALS;
    final boolean quarrel = quarrelRoll < (equals ? Math.max(temper, otherTemper) : rebukeChance);
    final int turns = quarrel ? Math.max(1, count / 2) : count;
    final List<Line> lines = new ArrayList<>(count);
    for (int index = 0; index < count; index++) {
      final boolean opener = index % 2 == 0;
      final boolean sharp = index >= turns && (equals || standing.leads(opener));
      lines.add(new Line(opener, sharp ? Tone.ARGUE : Tone.TALK));
    }
    return List.copyOf(lines);
  }
}
