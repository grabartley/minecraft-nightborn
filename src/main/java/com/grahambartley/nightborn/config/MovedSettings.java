package com.grahambartley.nightborn.config;

import java.util.List;

final class MovedSettings {

  record Move(String section, String key, Setting<?> setting) {

    String id() {
      return section + "." + key;
    }
  }

  private static final List<Move> MOVES =
      List.of(
          new Move("households", "answerNights", DuelSettings.ANSWER_NIGHTS),
          new Move("households", "repeatNights", DuelSettings.REPEAT_NIGHTS),
          new Move("households", "duelReach", DuelSettings.DUEL_REACH),
          new Move("households", "duelRadius", DuelSettings.DUEL_RADIUS));

  private MovedSettings() {}

  static List<Move> formerPlaces(final Setting<?> setting) {
    return formerPlaces(MOVES, setting);
  }

  static List<Move> formerPlaces(final List<Move> moves, final Setting<?> setting) {
    return moves.stream().filter(move -> move.setting().equals(setting)).toList();
  }
}
