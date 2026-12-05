package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.mob.brain.ActionReadiness;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;

public final class HunterSupport {

  public static final Identifier HOLY_WATER = Identifier.of(Nightborn.MOD_ID, "holy_water");
  public static final Identifier CRUCIFIX = Identifier.of(Nightborn.MOD_ID, "crucifix");
  public static final Identifier HAND_CROSSBOW_ACTION =
      Identifier.of(Nightborn.MOD_ID, "hand_crossbow");

  public record Moment(
      boolean foe,
      double distance,
      boolean busy,
      boolean canThrow,
      boolean raised,
      boolean resting) {}

  private HunterSupport() {}

  public static List<ActionReadiness> actions(
      final boolean holyWater,
      final boolean crucifix,
      final Optional<Boolean> handCrossbow,
      final Moment moment,
      final double wardRange) {
    final List<ActionReadiness> actions = new ArrayList<>(3);
    if (holyWater) {
      actions.add(
          ActionReadiness.of(
              HOLY_WATER,
              moment.foe() && !moment.busy() && moment.canThrow(),
              HunterActionTimer.THROW_COOLDOWN_TICKS));
    }
    if (crucifix) {
      actions.add(
          ActionReadiness.of(
              CRUCIFIX,
              moment.foe() && !moment.busy() && !moment.resting() && moment.distance() <= wardRange,
              0,
              moment.raised()));
    }
    handCrossbow.ifPresent(
        loaded ->
            actions.add(
                ActionReadiness.of(
                    HAND_CROSSBOW_ACTION, moment.foe() && !moment.busy() && loaded, 0)));
    return actions;
  }
}
