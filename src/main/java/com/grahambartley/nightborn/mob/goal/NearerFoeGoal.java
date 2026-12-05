package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.boss.BossTargets;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.brain.GroupViews;
import com.grahambartley.nightborn.mob.combat.CheckPace;
import com.grahambartley.nightborn.mob.combat.MobFighter;
import com.grahambartley.nightborn.mob.combat.NearerFoe;
import java.util.EnumSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.IntSupplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import org.jetbrains.annotations.Nullable;

public final class NearerFoeGoal extends Goal {

  private final MobEntity mob;
  private final MobFighter fighter;
  private final IntSupplier nearerBy;
  @Nullable private LivingEntity nearer;
  private long nextCheck;

  public <T extends MobEntity & MobFighter> NearerFoeGoal(final T mob, final IntSupplier nearerBy) {
    this.mob = mob;
    this.fighter = mob;
    this.nearerBy = nearerBy;
    setControls(EnumSet.noneOf(Control.class));
  }

  @Override
  public boolean canStart() {
    final long now = mob.getWorld().getTime();
    final LivingEntity target = mob.getTarget();
    if (now < nextCheck || target == null) {
      return false;
    }
    nextCheck = CheckPace.next(now);
    final List<LivingEntity> foes =
        GroupViews.foes(mob).stream()
            .filter(
                foe ->
                    foe != target
                        && !BossTargets.untouchable(foe)
                        && !Downed.helpless(foe)
                        && mob.canTarget(foe)
                        && mob.canSee(foe))
            .toList();
    final OptionalInt pick =
        NearerFoe.nearer(
            mob.distanceTo(target),
            foes.stream().map(foe -> (double) mob.distanceTo(foe)).toList(),
            nearerBy.getAsInt(),
            NearerFoe.busy(fighter.mobFighting().telling(), mob.handSwinging, Holds.still(mob)));
    nearer = pick.isPresent() ? foes.get(pick.getAsInt()) : null;
    return nearer != null;
  }

  @Override
  public boolean shouldContinue() {
    return false;
  }

  @Override
  public void start() {
    mob.setTarget(nearer);
    nearer = null;
  }
}
