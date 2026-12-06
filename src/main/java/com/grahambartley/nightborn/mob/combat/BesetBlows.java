package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.brain.GroupViews;
import com.grahambartley.nightborn.skill.Powers;
import net.minecraft.entity.LivingEntity;

public final class BesetBlows {

  public static final float REACH = 16.0F;

  private BesetBlows() {}

  public static float scale(final LivingEntity victim, final float amount) {
    if (!(victim instanceof VampireEntity vampire) || vampire.stage().body().beset() <= 0.0) {
      return amount;
    }
    final int foes =
        (int)
            GroupViews.foes(vampire).stream()
                .filter(foe -> Powers.foe(foe) == vampire && vampire.distanceTo(foe) <= REACH)
                .count();
    return amount * vampire.stage().body().besetScale(foes);
  }
}
