package com.grahambartley.nightborn.boss;

import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public final class BossTargets {

  private BossTargets() {}

  public static boolean untouchable(final Entity entity) {
    return entity instanceof ArenaFighter boss
        && boss.bossFight().untouchable(entity.getWorld().getTime());
  }

  public static boolean keeperFoe(final LivingEntity target, final Predicate<LivingEntity> foe) {
    return BossWard.keeper(target) && BossWard.bossOf(target).filter(foe).isPresent();
  }

  public static boolean wardKeeper(final BossFight fight, final Entity candidate) {
    return fight.wardKeepers().contains(candidate);
  }
}
