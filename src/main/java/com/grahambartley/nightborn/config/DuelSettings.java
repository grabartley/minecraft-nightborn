package com.grahambartley.nightborn.config;

import java.util.List;

public record DuelSettings(int answerNights, int repeatNights, int duelReach, int duelRadius) {

  static final String SECTION = "duels";

  public static final IntSetting ANSWER_NIGHTS =
      new IntSetting(SECTION, "answerNights", 3, 1, 30, c -> c.duels().answerNights());
  public static final IntSetting REPEAT_NIGHTS =
      new IntSetting(SECTION, "repeatNights", 7, 0, 60, c -> c.duels().repeatNights());
  public static final IntSetting DUEL_REACH =
      new IntSetting(SECTION, "duelReach", 6, 2, 32, c -> c.duels().duelReach());
  public static final IntSetting DUEL_RADIUS =
      new IntSetting(SECTION, "duelRadius", 8, 4, 32, c -> c.duels().duelRadius());

  public static final List<Setting<?>> SETTINGS =
      List.of(ANSWER_NIGHTS, REPEAT_NIGHTS, DUEL_REACH, DUEL_RADIUS);

  public DuelSettings {
    answerNights = ANSWER_NIGHTS.clamp(answerNights);
    repeatNights = REPEAT_NIGHTS.clamp(repeatNights);
    duelReach = DUEL_REACH.clamp(duelReach);
    duelRadius = DUEL_RADIUS.clamp(duelRadius);
  }

  static DuelSettings from(final SettingValues values) {
    return new DuelSettings(
        values.get(ANSWER_NIGHTS),
        values.get(REPEAT_NIGHTS),
        values.get(DUEL_REACH),
        values.get(DUEL_RADIUS));
  }
}
