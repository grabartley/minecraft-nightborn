package com.grahambartley.nightborn.boss;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Box;

public final class BossTargets {

  static final double KEEPER_REACH = 48.0;

  private BossTargets() {}

  public static boolean untouchable(final Entity entity) {
    return entity instanceof ArenaFighter boss
        && boss.bossFight().untouchable(entity.getWorld().getTime());
  }

  public static Optional<MobEntity> bossOf(final Entity keeper) {
    if (!BossWard.keeper(keeper)) {
      return Optional.empty();
    }
    return keeper
        .getWorld()
        .getEntitiesByClass(
            MobEntity.class,
            new Box(keeper.getPos(), keeper.getPos()).expand(KEEPER_REACH),
            boss -> boss instanceof ArenaFighter fighter && fighter.bossFight().keeps(keeper))
        .stream()
        .findFirst();
  }

  public static boolean keeperFoe(final LivingEntity target, final Predicate<LivingEntity> foe) {
    final boolean keeper = BossWard.keeper(target);
    return keeperFoe(keeper, keeper && bossOf(target).filter(foe).isPresent());
  }

  public static boolean keeperFoe(final boolean keeper, final boolean bossFoe) {
    return keeper && bossFoe;
  }

  public static boolean wardKeeper(final MobEntity boss, final Entity candidate) {
    return boss instanceof ArenaFighter fighter
        && fighter.bossFight().wardKeepers().contains(candidate);
  }
}
