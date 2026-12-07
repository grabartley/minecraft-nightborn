package com.grahambartley.nightborn.client;

import org.lwjgl.glfw.GLFW;

public enum DefaultKeys {
  SKILLS(GLFW.GLFW_KEY_K),
  POWER_1(GLFW.GLFW_KEY_R),
  POWER_2(GLFW.GLFW_KEY_G),
  POWER_3(GLFW.GLFW_KEY_V),
  POWER_4(GLFW.GLFW_KEY_B),
  POWER_5(GLFW.GLFW_KEY_N),
  LEVITATE(GLFW.GLFW_KEY_H),
  TURNING_BITE(GLFW.GLFW_KEY_J),
  TAKE_OFF_LIMB(GLFW.GLFW_KEY_U),
  FIRE_OFF_HAND(GLFW.GLFW_KEY_Z),
  CHANGE_FORM(GLFW.GLFW_KEY_LEFT_ALT);

  private static final DefaultKeys[] POWERS = {POWER_1, POWER_2, POWER_3, POWER_4, POWER_5};

  private final int code;

  DefaultKeys(final int code) {
    this.code = code;
  }

  public int code() {
    return code;
  }

  public static DefaultKeys power(final int slot) {
    return POWERS[slot];
  }

  public static int powers() {
    return POWERS.length;
  }
}
