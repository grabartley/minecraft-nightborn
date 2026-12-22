package com.grahambartley.nightborn.seeker;

import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKinds;

public final class SeekerPowers {

  static final PowerGroup ONE_ONLY =
      new PowerGroup("A power reads a scene, marks, sees or reveals, one only");

  private SeekerPowers() {}

  public static void register() {
    PowerKinds.register("read_scene", ScenePower.class, ScenePower.CODEC);
    PowerKinds.register("mark_quarry", MarkPower.class, MarkPower.CODEC);
    PowerKinds.register("true_sight", SightPower.class, SightPower.CODEC);
    PowerKinds.register("revelation", RevealPower.class, RevealPower.CODEC);
  }
}
