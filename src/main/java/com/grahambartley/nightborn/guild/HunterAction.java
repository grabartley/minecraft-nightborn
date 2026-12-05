package com.grahambartley.nightborn.guild;

import software.bernie.geckolib.animation.RawAnimation;

public enum HunterAction {
  NONE("", false, 0, 0),
  CROSSBOW_SHOT("crossbow_shot", false, 12, 20),
  THROW_HOLY_WATER("throw_holy_water", false, 8, 16),
  RAISE_CRUCIFIX("raise_crucifix", true, 0, 0),
  LOWER_CRUCIFIX("lower_crucifix", false, 0, 0),
  SHEATHE_WEAPON("sheathe_weapon", false, 0, 6),
  DRAW_WEAPON("draw_weapon", false, 0, 6),
  HAND_CROSSBOW_SHOT_LEFT("hand_crossbow_shot_left", false, 0, 10),
  HAND_CROSSBOW_SHOT_RIGHT("hand_crossbow_shot_right", false, 0, 10),
  HAND_CROSSBOW_RELOAD_LEFT("hand_crossbow_reload_left", true, 0, 0),
  HAND_CROSSBOW_RELOAD_RIGHT("hand_crossbow_reload_right", true, 0, 0),
  PISTOL_AIM_LEFT("pistol_aim_left", false, 10, 11),
  PISTOL_AIM_RIGHT("pistol_aim_right", false, 10, 11),
  PISTOL_SHOT_LEFT("pistol_shot_left", false, 0, 12),
  PISTOL_SHOT_RIGHT("pistol_shot_right", false, 0, 12),
  PISTOL_MISFIRE_LEFT("pistol_misfire_left", false, 0, 12),
  PISTOL_MISFIRE_RIGHT("pistol_misfire_right", false, 0, 12),
  PISTOL_PRIME_LEFT("pistol_prime_left", true, 0, 0),
  PISTOL_PRIME_RIGHT("pistol_prime_right", true, 0, 0),
  PISTOL_SEAT_LEFT("pistol_seat_left", true, 0, 0),
  PISTOL_SEAT_RIGHT("pistol_seat_right", true, 0, 0),
  PISTOL_RAM_LEFT("pistol_ram_left", true, 0, 0),
  PISTOL_RAM_RIGHT("pistol_ram_right", true, 0, 0);

  public static final int LOWER_TICKS = 6;

  private final String animation;
  private final RawAnimation clip;
  private final int releaseTick;
  private final int lengthTicks;

  HunterAction(
      final String animation, final boolean loops, final int releaseTick, final int lengthTicks) {
    this.animation = animation;
    this.clip =
        loops ? RawAnimation.begin().thenLoop(animation) : RawAnimation.begin().thenPlay(animation);
    this.releaseTick = releaseTick;
    this.lengthTicks = lengthTicks;
  }

  public String animation() {
    return animation;
  }

  public RawAnimation clip() {
    return clip;
  }

  public int releaseTick() {
    return releaseTick;
  }

  public int lengthTicks() {
    return lengthTicks;
  }

  public boolean timed() {
    return lengthTicks > 0;
  }

  public static HunterAction byAnimation(final String animation) {
    for (final HunterAction action : values()) {
      if (action.animation.equals(animation)) {
        return action;
      }
    }
    return NONE;
  }

  public static HunterAction byIndex(final int index) {
    final HunterAction[] actions = values();
    return index >= 0 && index < actions.length ? actions[index] : NONE;
  }
}
