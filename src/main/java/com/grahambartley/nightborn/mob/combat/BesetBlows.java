package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.brain.GroupViews;
import com.grahambartley.nightborn.skill.Powers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

public final class BesetBlows {

  public static final float REACH = 16.0F;

  private BesetBlows() {}

  public static float scale(
      final LivingEntity victim, final DamageSource source, final float amount) {
    if (!(victim instanceof VampireEntity vampire)
        || !blow(source.getAttacker() instanceof LivingEntity, vampire.stage().body().beset())) {
      return amount;
    }
    final int foes =
        (int)
            GroupViews.foes(vampire).stream()
                .filter(foe -> besets(Powers.foe(foe) == vampire, vampire.distanceTo(foe)))
                .count();
    return amount * vampire.stage().body().besetScale(foes);
  }

  public static boolean blow(final boolean dealtByAFoe, final double beset) {
    return dealtByAFoe && beset > 0.0;
  }

  public static boolean besets(final boolean fightsIt, final double distance) {
    return fightsIt && distance <= REACH;
  }
}
