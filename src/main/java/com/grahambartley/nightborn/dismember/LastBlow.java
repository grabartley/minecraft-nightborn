package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.mixin.DamageTrackerAccessor;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageRecord;
import net.minecraft.entity.damage.DamageSource;

public final class LastBlow {

  private LastBlow() {}

  public static float taken(
      final LivingEntity victim, final DamageSource source, final float dealt) {
    return taken(
        ((DamageTrackerAccessor) victim.getDamageTracker()).nightborn$recentDamage(),
        source,
        dealt);
  }

  static float taken(
      final List<DamageRecord> recent, final DamageSource source, final float dealt) {
    if (recent.isEmpty() || recent.getLast().damageSource() != source) {
      return dealt;
    }
    return recent.getLast().damage();
  }
}
