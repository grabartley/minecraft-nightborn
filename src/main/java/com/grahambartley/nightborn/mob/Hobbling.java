package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.Handedness;
import com.grahambartley.nightborn.dismember.LimbLoss;
import com.grahambartley.nightborn.dismember.LimbLosses;
import com.grahambartley.nightborn.dismember.LimbPenalties;
import java.util.Optional;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;

public final class Hobbling {

  private Hobbling() {}

  public static Optional<HobbleClip> clip(final LivingEntity entity, final float limbSwing) {
    final BodyState body = Dismemberment.state(entity);
    return HobbleClip.of(
        new HobbleClip.Cue(
            LimbLosses.of(body, Handedness.natural(entity), LimbPenalties.aloft(entity))
                .contains(LimbLoss.ONE_LEG),
            !body.missing(BodyPart.LEFT_LEG),
            entity.getPose() == EntityPose.STANDING && !entity.hasVehicle(),
            limbSwing,
            entity.hurtTime > 0));
  }
}
