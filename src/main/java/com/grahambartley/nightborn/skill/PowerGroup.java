package com.grahambartley.nightborn.skill;

public record PowerGroup(String rule) {

  public static final PowerGroup MOVES =
      new PowerGroup("A power moves or changes its caster in one way only");
}
