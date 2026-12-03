package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.feeding.BiteGrips;
import com.grahambartley.nightborn.mixin.DamageTrackerAccessor;
import com.grahambartley.nightborn.sun.SunFire;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.GameRules;

public final class HealGate {

  static final int TICKS_PER_SECOND = 20;

  private HealGate() {}

  public record Signs(
      boolean naturalRegeneration,
      boolean downed,
      boolean bleeding,
      boolean sunBurning,
      boolean held,
      boolean recentlyHurt) {

    public boolean open() {
      return naturalRegeneration && !downed && !bleeding && !sunBurning && !held && !recentlyHurt;
    }
  }

  public static boolean open(final LivingEntity vampire, final int pauseSeconds) {
    return new Signs(
            vampire.getWorld().getGameRules().getBoolean(GameRules.NATURAL_REGENERATION),
            Downed.helpless(vampire),
            Wounds.bleeding(vampire),
            SunFire.burning(vampire),
            BiteGrips.heldBy(vampire).isPresent(),
            paused(
                vampire.age
                    - ((DamageTrackerAccessor) vampire.getDamageTracker())
                        .nightborn$ageOnLastDamage(),
                pauseSeconds))
        .open();
  }

  public static boolean paused(final int ticksSinceHurt, final int pauseSeconds) {
    return ticksSinceHurt < pauseSeconds * TICKS_PER_SECOND;
  }
}
