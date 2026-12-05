package com.grahambartley.nightborn.balance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;

public final class ShotRows {

  static final String SHOT = " shot";
  static final String INTERRUPT = " interrupt";

  public record Row(String matchup, String weapon, int shots, int interrupts) {

    public double share() {
      return shots == 0 ? 0.0 : (double) interrupts / shots;
    }
  }

  private ShotRows() {}

  public static String shot(final Item weapon) {
    return HandTags.name(Registries.ITEM.getId(weapon)) + SHOT;
  }

  public static String interrupt(final Item weapon) {
    return HandTags.name(Registries.ITEM.getId(weapon)) + INTERRUPT;
  }

  public static List<Row> of(final String matchup, final Map<String, Integer> used) {
    final List<Row> rows = new ArrayList<>();
    for (final Map.Entry<String, Integer> entry : used.entrySet()) {
      if (entry.getKey().endsWith(SHOT)) {
        final String weapon = entry.getKey().substring(0, entry.getKey().length() - SHOT.length());
        rows.add(
            new Row(matchup, weapon, entry.getValue(), used.getOrDefault(weapon + INTERRUPT, 0)));
      }
    }
    return rows;
  }

  public static List<Row> of(final List<MatchupRow> rows) {
    final List<Row> out = new ArrayList<>();
    for (final MatchupRow row : rows) {
      if (row.matchup().sameTierNpc(Scene.OPEN, 1)) {
        for (final Side side : Side.values()) {
          out.addAll(of(row.matchup().key() + ", " + side.label(), row.statsOf(side).powers()));
        }
      }
    }
    return out;
  }
}
