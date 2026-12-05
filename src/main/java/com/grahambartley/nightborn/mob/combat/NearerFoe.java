package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.hold.Holds;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.entity.mob.MobEntity;

public final class NearerFoe {

  private NearerFoe() {}

  public static boolean busy(final MobEntity mob) {
    return busy(
        mob instanceof MobFighter fighter && fighter.mobFighting().telling(),
        mob.handSwinging,
        Holds.still(mob));
  }

  public static boolean busy(final boolean windingUp, final boolean swinging, final boolean held) {
    return windingUp || swinging || held;
  }

  public static OptionalInt nearer(
      final double current, final List<Double> others, final int nearerBy, final boolean busy) {
    if (busy || nearerBy <= 0) {
      return OptionalInt.empty();
    }
    int best = -1;
    for (int each = 0; each < others.size(); each++) {
      if (best < 0 || others.get(each) < others.get(best)) {
        best = each;
      }
    }
    return best >= 0 && others.get(best) < current - nearerBy
        ? OptionalInt.of(best)
        : OptionalInt.empty();
  }
}
