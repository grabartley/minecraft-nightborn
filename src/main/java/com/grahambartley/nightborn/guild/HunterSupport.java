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
  public static final Identifier PISTOL_ACTION = Identifier.of(Nightborn.MOD_ID, "pistol");
  public static final Identifier MUSKETOON_ACTION = Identifier.of(Nightborn.MOD_ID, "musketoon");
  public static final Identifier CHANGE_FORM = Identifier.of(Nightborn.MOD_ID, "change_form");
  public static final Identifier TRICK_CAST = Identifier.of(Nightborn.MOD_ID, "trick_cast");

  public record Moment(
      boolean foe,
      double distance,
      boolean busy,
      boolean canThrow,
      boolean raised,
      boolean resting) {}

  private HunterSupport() {}

  public static Optional<ActionReadiness> changeForm(
      final boolean trickInHand, final boolean changing, final boolean opens, final Moment moment) {
    return trickInHand
        ? Optional.of(
            ActionReadiness.of(
                CHANGE_FORM, moment.foe() && !moment.busy() && !changing && opens, 0))
        : Optional.empty();
  }

  public static Optional<ActionReadiness> cast(
      final boolean castsNow, final boolean casting, final boolean cooling, final Moment moment) {
    return castsNow
        ? Optional.of(
            ActionReadiness.of(
                TRICK_CAST, moment.foe() && !moment.busy() && !casting && !cooling, 0))
        : Optional.empty();
  }

  public static List<ActionReadiness> actions(
      final boolean holyWater,
      final boolean crucifix,
      final Optional<Boolean> handCrossbow,
      final Optional<Boolean> pistol,
      final Optional<Boolean> musketoon,
      final Moment moment,
      final double wardRange) {
    final List<ActionReadiness> actions = new ArrayList<>(5);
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
    pistol.ifPresent(
        loaded ->
            actions.add(
                ActionReadiness.of(PISTOL_ACTION, moment.foe() && !moment.busy() && loaded, 0)));
    musketoon.ifPresent(
        clear ->
            actions.add(
                ActionReadiness.of(MUSKETOON_ACTION, moment.foe() && !moment.busy() && clear, 0)));
    return actions;
  }
}
