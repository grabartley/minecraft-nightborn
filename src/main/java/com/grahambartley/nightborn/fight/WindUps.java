package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.mob.brain.TargetSigns;
import com.grahambartley.nightborn.mob.combat.MobFighter;
import com.grahambartley.nightborn.slayer.Charges;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;

public final class WindUps {

  private WindUps() {}

  public static boolean windingUp(final LivingEntity body) {
    return WindUp.windingUp(
        body instanceof MobFighter fighter && fighter.mobFighting().telling(),
        body instanceof MobEntity && body.handSwinging,
        body.getHandSwingProgress(1.0F),
        body instanceof MobEntity mob
            && mob.getTarget() != null
            && mob.isInAttackRange(mob.getTarget()),
        Charges.charging(body, WindUp.CHARGE_FLIGHT_TICKS),
        TargetSigns.airborne(
            body.isOnGround(), body.isInFluid(), body.isClimbing(), body.hasVehicle()));
  }
}
