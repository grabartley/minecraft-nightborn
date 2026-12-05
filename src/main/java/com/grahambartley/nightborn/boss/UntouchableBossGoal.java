package com.grahambartley.nightborn.boss;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.brain.GroupViews;
import com.grahambartley.nightborn.mob.combat.CheckPace;
import com.grahambartley.nightborn.mob.combat.MobFighter;
import com.grahambartley.nightborn.mob.combat.NearerFoe;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import org.jetbrains.annotations.Nullable;

public final class UntouchableBossGoal extends Goal {

  private final MobEntity mob;
  @Nullable private MobEntity boss;
  @Nullable private LivingEntity chosen;
  @Nullable private LivingEntity next;
  private long nextCheck;

  public UntouchableBossGoal(final MobEntity mob) {
    this.mob = mob;
    setControls(EnumSet.noneOf(Control.class));
  }

  @Override
  public boolean canStart() {
    final long now = mob.getWorld().getTime();
    if (now < nextCheck) {
      return false;
    }
    nextCheck = CheckPace.next(now);
    final LivingEntity target = mob.getTarget();
    follow(target);
    if (boss == null) {
      return false;
    }
    final MobEntity fought = boss;
    final List<LivingEntity> keepers =
        ((ArenaFighter) fought).bossFight().wardKeepers().stream().filter(this::usable).toList();
    final List<LivingEntity> others = others(fought);
    next =
        switch (UntouchableSwitch.turn(
            new UntouchableSwitch.Situation(
                busy(),
                target == fought,
                !BossTargets.untouchable(fought),
                target != null && BossTargets.wardKeeper(fought, target),
                target != null && target != fought && usable(target),
                !keepers.isEmpty(),
                !others.isEmpty()))) {
          case STAY -> null;
          case KEEPER -> nearest(keepers);
          case OTHER -> nearest(others);
          case BOSS -> usable(fought) ? fought : null;
        };
    return next != null;
  }

  @Override
  public boolean shouldContinue() {
    return false;
  }

  @Override
  public void start() {
    mob.setTarget(next);
    chosen = next == boss ? null : next;
    next = null;
  }

  private void follow(@Nullable final LivingEntity target) {
    if (target instanceof MobEntity found && target instanceof ArenaFighter && found != boss) {
      boss = found;
      chosen = null;
    }
    if (boss != null
        && !UntouchableSwitch.keepsBoss(
            boss.isAlive() && !boss.isRemoved(),
            target == boss,
            chosen != null,
            target != null && target == chosen,
            target != null && BossTargets.wardKeeper(boss, target),
            target == null)) {
      boss = null;
      chosen = null;
    }
  }

  private boolean busy() {
    return NearerFoe.busy(
        mob instanceof MobFighter fighter && fighter.mobFighting().telling(),
        mob.handSwinging,
        Holds.still(mob));
  }

  private boolean usable(final LivingEntity candidate) {
    return candidate.isAlive() && !Downed.helpless(candidate) && mob.canTarget(candidate);
  }

  private List<LivingEntity> others(final MobEntity fought) {
    final Optional<Arena> arena = ((ArenaFighter) fought).bossFight().arena();
    return GroupViews.foes(mob).stream()
        .filter(
            foe ->
                foe != fought
                    && !BossTargets.wardKeeper(fought, foe)
                    && arena.map(a -> a.holds(foe.getX(), foe.getY(), foe.getZ())).orElse(true)
                    && !BossTargets.untouchable(foe)
                    && usable(foe))
        .toList();
  }

  @Nullable
  private LivingEntity nearest(final List<LivingEntity> candidates) {
    return candidates.stream().min(Comparator.comparingDouble(mob::squaredDistanceTo)).orElse(null);
  }
}
