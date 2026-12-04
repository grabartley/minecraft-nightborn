package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.dismember.LimbPenalties;
import com.grahambartley.nightborn.guild.GuildFighter;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;

public final class StrikeReach {

  private StrikeReach() {}

  public static boolean duellist(final boolean vampire, final boolean guild) {
    return vampire || guild;
  }

  public static double reach(final double base, final float limbReach) {
    return base * Math.max(0.0, 1.0 + limbReach);
  }

  public static boolean within(final double squaredDistance, final double reach) {
    return squaredDistance < reach * reach;
  }

  public static Optional<Boolean> inReach(final MobEntity mob, final LivingEntity target) {
    if (!duellist(Vampires.isVampire(mob), mob instanceof GuildFighter)) {
      return Optional.empty();
    }
    final double reach =
        reach(
            EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.value().getDefaultValue(),
            LimbPenalties.cost(mob).reach());
    return Optional.of(within(target.getBoundingBox().squaredMagnitude(mob.getEyePos()), reach));
  }
}
