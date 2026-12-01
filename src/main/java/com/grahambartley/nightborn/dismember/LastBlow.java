package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.mixin.DamageTrackerAccessor;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageRecord;
import net.minecraft.entity.damage.DamageSource;

public final class LastBlow {

  private LastBlow() {}

  public static float taken(
      final LivingEntity victim, final DamageSource source, final float dealt) {
    final List<DamageRecord> recent =
        ((DamageTrackerAccessor) victim.getDamageTracker()).nightborn$recentDamage();
    return taken(
        recent.isEmpty()
            ? Optional.empty()
            : Optional.of(recent.getLast())
                .filter(record -> record.damageSource() == source)
                .map(DamageRecord::damage),
        dealt);
  }

  static float taken(final Optional<Float> recorded, final float dealt) {
    return recorded.orElse(dealt);
  }
}
