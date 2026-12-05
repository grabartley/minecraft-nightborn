package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.guild.Footing;
import com.grahambartley.nightborn.mob.combat.FreeSpot;
import com.grahambartley.nightborn.mob.combat.NearerFoe;
import com.grahambartley.nightborn.mob.goal.DuelMeleeGoal;
import com.grahambartley.nightborn.mob.home.Housemates;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class VampireMeleeGoal extends DuelMeleeGoal {

  static final double MATES_WITHIN = 3.0;
  static final double REACH_MARGIN = 0.5;

  private final VampireEntity vampire;
  private final double speed;
  private long nextSpacing;

  VampireMeleeGoal(final VampireEntity vampire, final double speed) {
    super(vampire, speed);
    this.vampire = vampire;
    this.speed = speed;
  }

  @Override
  public void tick() {
    super.tick();
    final LivingEntity target = vampire.getTarget();
    final long now = vampire.getWorld().getTime();
    if (target == null || now < nextSpacing || !vampire.isInAttackRange(target)) {
      return;
    }
    nextSpacing = now + NearerFoe.CHECK_TICKS;
    final double gap = vampire.stage().combat().spacing();
    final List<Vec3d> mates =
        vampire
            .getWorld()
            .getEntitiesByClass(
                VampireEntity.class,
                vampire.getBoundingBox().expand(MATES_WITHIN),
                mate ->
                    mate != vampire
                        && mate.isAlive()
                        && mate.getTarget() == target
                        && Housemates.share(vampire.homeLife().home(), mate.homeLife().home()))
            .stream()
            .map(VampireEntity::getPos)
            .toList();
    if (!FreeSpot.crowded(vampire.getPos(), mates, gap)) {
      return;
    }
    final double radius = (target.getWidth() + vampire.getWidth()) / 2.0 + REACH_MARGIN;
    FreeSpot.pick(
            vampire.getPos(),
            FreeSpot.ring(target.getPos(), radius).stream()
                .filter(
                    spot ->
                        Footing.favor(vampire, BlockPos.ofFloored(spot), vampire.getWorld())
                            >= 0.0F)
                .toList(),
            mates,
            gap)
        .ifPresent(spot -> vampire.getNavigation().startMovingTo(spot.x, spot.y, spot.z, speed));
  }
}
