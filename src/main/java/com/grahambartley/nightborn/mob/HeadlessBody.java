package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.HeadlessRules;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;

public final class HeadlessBody {

  private HeadlessBody() {}

  public static Optional<HeadlessClip> clip(final LivingEntity entity, final float limbSwing) {
    return HeadlessClip.of(
        HeadlessClip.Cue.of(
            Dismemberment.state(entity),
            entity.isAlive(),
            entity.getPose(),
            entity.hasVehicle(),
            limbSwing,
            entity.handSwinging,
            entity.hurtTime));
  }

  public static boolean gropes(final LivingEntity entity) {
    return clip(entity, 0.0F).isPresent();
  }

  public static boolean headless(final LivingEntity entity) {
    return HeadlessRules.headless(Dismemberment.state(entity));
  }
}
