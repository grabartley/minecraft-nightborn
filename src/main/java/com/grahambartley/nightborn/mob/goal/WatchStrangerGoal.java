package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.court.CourtHead;
import com.grahambartley.nightborn.mob.court.Guarding;
import com.grahambartley.nightborn.mob.home.StrangerWatch;
import com.grahambartley.nightborn.mob.home.WatchedStranger;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class WatchStrangerGoal extends Goal {

  static final int NOTICE_CHANCE = 40;
  static final int LONGEST_WATCH_TICKS = 600;
  static final int REPATH_TICKS = 10;
  static final double FOLLOW_SPEED = 0.9;

  private final VampireEntity vampire;
  @Nullable private PlayerEntity stranger;
  private Optional<CourtHead> court = Optional.empty();
  private int watched;
  private int repath;

  public WatchStrangerGoal(final VampireEntity vampire) {
    this.vampire = vampire;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    if (vampire.getRandom().nextInt(NOTICE_CHANCE) != 0 || !calm()) {
      return false;
    }
    stranger =
        vampire
            .getWorld()
            .getClosestPlayer(
                vampire.getX(),
                vampire.getY(),
                vampire.getZ(),
                StrangerWatch.NOTICE_RANGE,
                player ->
                    StrangerWatch.stranger(
                        Vampires.isVampire((PlayerEntity) player),
                        player.isSpectator() || ((PlayerEntity) player).isCreative()));
    return stranger != null;
  }

  @Override
  public boolean shouldContinue() {
    return stranger != null
        && stranger.isAlive()
        && watched < LONGEST_WATCH_TICKS
        && calm()
        && StrangerWatch.keepsWatching(
            vampire.distanceTo(stranger),
            vampire
                .homeLife()
                .withinRoam(vampire, ServerConfigService.current().mobs().vampireHomeRadius()));
  }

  @Override
  public void start() {
    watched = 0;
    repath = 0;
    court = CourtHead.over(vampire);
    if (stranger != null) {
      WatchedStranger.watch(vampire, stranger.getUuid());
    }
  }

  @Override
  public void tick() {
    if (stranger == null) {
      return;
    }
    watched++;
    vampire.getLookControl().lookAt(stranger, 30.0F, 30.0F);
    final StrangerWatch.Move move = StrangerWatch.move(vampire.distanceTo(stranger));
    if (move != StrangerWatch.Move.WARN && guardHead(stranger)) {
      return;
    }
    switch (move) {
      case FOLLOW -> {
        if (--repath <= 0) {
          repath = REPATH_TICKS;
          vampire.getNavigation().startMovingTo(stranger, FOLLOW_SPEED);
        }
      }
      case WATCH -> vampire.getNavigation().stop();
      case WARN -> {
        vampire.getNavigation().stop();
        vampire.warnOff();
      }
    }
  }

  private boolean guardHead(final PlayerEntity near) {
    final Optional<CourtHead> guarded =
        court.filter(
            found ->
                found.head().isAlive()
                    && Guarding.guards(
                        found.head().squaredDistanceTo(near), StrangerWatch.NOTICE_RANGE));
    guarded.ifPresent(
        found -> {
          if (--repath <= 0) {
            repath = REPATH_TICKS;
            final Vec3d spot =
                Guarding.spot(
                    found.head().getPos(),
                    near.getPos(),
                    found.court().guardReach(),
                    Guarding.flank(vampire.getUuid().hashCode()));
            vampire.getNavigation().startMovingTo(spot.x, spot.y, spot.z, FOLLOW_SPEED);
          }
        });
    return guarded.isPresent();
  }

  @Override
  public void stop() {
    stranger = null;
    court = Optional.empty();
    WatchedStranger.stop(vampire);
    vampire.getNavigation().stop();
  }

  private boolean calm() {
    return StrangerWatch.calm(
        vampire.getTarget() != null,
        vampire.isSleeping(),
        vampire.hungry(),
        Downed.state(vampire) != null);
  }
}
