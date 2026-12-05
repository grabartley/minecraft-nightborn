package com.grahambartley.nightborn.config;

import java.util.List;

public record TrickSettings(int trickChangeTicks, int trickRememberTicks, int trickStrikeTicks) {

  static final String SECTION = GearSettings.SECTION;

  public static final IntSetting TRICK_CHANGE_TICKS =
      new IntSetting(SECTION, "trickChangeTicks", 6, 1, 40, c -> c.tricks().trickChangeTicks());
  public static final IntSetting TRICK_REMEMBER_TICKS =
      new IntSetting(
          SECTION, "trickRememberTicks", 10, 0, 40, c -> c.tricks().trickRememberTicks());
  public static final IntSetting TRICK_STRIKE_TICKS =
      new IntSetting(SECTION, "trickStrikeTicks", 10, 0, 40, c -> c.tricks().trickStrikeTicks());

  public static final List<Setting<?>> SETTINGS =
      List.of(TRICK_CHANGE_TICKS, TRICK_REMEMBER_TICKS, TRICK_STRIKE_TICKS);

  public TrickSettings {
    trickChangeTicks = TRICK_CHANGE_TICKS.clamp(trickChangeTicks);
    trickRememberTicks = TRICK_REMEMBER_TICKS.clamp(trickRememberTicks);
    trickStrikeTicks = TRICK_STRIKE_TICKS.clamp(trickStrikeTicks);
  }

  static TrickSettings from(final SettingValues values) {
    return new TrickSettings(
        values.get(TRICK_CHANGE_TICKS),
        values.get(TRICK_REMEMBER_TICKS),
        values.get(TRICK_STRIKE_TICKS));
  }
}
