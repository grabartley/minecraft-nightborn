package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.guild.Footing;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.combat.CheckPace;
import com.grahambartley.nightborn.mob.combat.FreeSpot;
import com.grahambartley.nightborn.mob.home.Housemates;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public final class VampireMeleeGoal extends DuelMeleeGoal {

  static final double REACH_MARGIN = 0.5;
  static final double ARRIVED = 0.3;
  static final int SPACING_TICKS = CheckPace.TICKS * 2;

  private final VampireEntity vampire;
  private final double speed;
  @Nullable private Vec3d spot;
  private long spotUntil;
  private long nextSpacing;

  public VampireMeleeGoal(final VampireEntity vampire, final double speed) {
    super(vampire, speed);
    this.vampire = vampire;
    this.speed = speed;
  }

  @Override
  public void tick() {
    super.tick();
    final LivingEntity target = vampire.getTarget();
    if (target == null) {
      return;
    }
    final long now = vampire.getWorld().getTime();
    if (spot != null && (now > spotUntil || FreeSpot.flat(vampire.getPos(), spot) <= ARRIVED)) {
      spot = null;
    }
    if (spot == null && now >= nextSpacing && vampire.isInAttackRange(target)) {
      nextSpacing = CheckPace.next(now);
      spot = freeSpot(target);
      spotUntil = now + SPACING_TICKS;
    }
    if (spot != null) {
      vampire.getNavigation().stop();
      vampire.getMoveControl().moveTo(spot.x, spot.y, spot.z, speed);
    }
  }

  @Override
  public void stop() {
    super.stop();
    spot = null;
  }

  @Nullable
  private Vec3d freeSpot(final LivingEntity target) {
    final double gap = vampire.stage().combat().spacing();
    final double radius = (target.getWidth() + vampire.getWidth()) / 2.0 + REACH_MARGIN;
    final List<Vec3d> mates =
        vampire
            .getWorld()
            .getEntitiesByClass(
                VampireEntity.class,
                vampire.getBoundingBox().expand(gap + radius * 2.0),
                mate ->
                    mate != vampire
                        && mate.isAlive()
                        && mate.getTarget() == target
                        && Housemates.share(vampire.homeLife().home(), mate.homeLife().home()))
            .stream()
            .map(VampireEntity::getPos)
            .toList();
    if (!FreeSpot.crowded(vampire.getPos(), mates, gap)) {
      return null;
    }
    return FreeSpot.pick(
            vampire.getPos(),
            FreeSpot.ring(target.getPos(), radius).stream()
                .filter(
                    each ->
                        Footing.favor(vampire, BlockPos.ofFloored(each), vampire.getWorld())
                            >= 0.0F)
                .toList(),
            mates,
            gap)
        .orElse(null);
  }
}
