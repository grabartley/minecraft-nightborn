package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.HeadlessRules;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;

public final class HeadlessBody {

  private HeadlessBody() {}

  public static Optional<HeadlessClip> clip(
      final LivingEntity entity, final float limbSwing, final boolean reaching) {
    return HeadlessClip.of(cue(entity, limbSwing, reaching));
  }

  public static boolean gropes(final LivingEntity entity) {
    return HeadlessClip.gropes(cue(entity, 0.0F, false));
  }

  public static boolean headless(final LivingEntity entity) {
    return HeadlessRules.headless(Dismemberment.state(entity));
  }

  public static boolean fallsBeheaded(final LivingEntity entity) {
    return HeadlessRules.fallsBeheaded(
        entity.isAlive(), headless(entity), Vampires.isVampire(entity));
  }

  private static HeadlessClip.Cue cue(
      final LivingEntity entity, final float limbSwing, final boolean reaching) {
    return HeadlessClip.Cue.of(
        Dismemberment.state(entity),
        entity.isAlive(),
        entity.getPose(),
        entity.hasVehicle(),
        limbSwing,
        reaching,
        entity.hurtTime);
  }
}
