package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.Handedness;
import com.grahambartley.nightborn.dismember.LimbPenalties;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;

public final class Hobbling {

  private Hobbling() {}

  public static Optional<HobbleClip> clip(final LivingEntity entity, final float limbSwing) {
    return HobbleClip.of(
        HobbleClip.Cue.of(
            Dismemberment.state(entity),
            Handedness.natural(entity),
            LimbPenalties.aloft(entity),
            entity.getPose(),
            entity.hasVehicle(),
            limbSwing,
            entity.hurtTime));
  }

  public static boolean hobbles(final LivingEntity entity) {
    return clip(entity, 0.0F).isPresent();
  }
}
