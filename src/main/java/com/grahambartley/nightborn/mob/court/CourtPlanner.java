package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.household.Conversation;
import com.grahambartley.nightborn.mob.household.FurnitureKind;
import com.grahambartley.nightborn.mob.household.FurniturePick;
import com.grahambartley.nightborn.mob.household.FurnitureUse;
import com.grahambartley.nightborn.mob.household.HouseholdTask;
import com.grahambartley.nightborn.mob.household.NightPhase;
import com.grahambartley.nightborn.mob.household.SitTask;
import com.grahambartley.nightborn.mob.household.StandTask;
import com.grahambartley.nightborn.mob.stage.StageCourt;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class CourtPlanner {

  private CourtPlanner() {}

  public static Optional<HouseholdTask> throne(
      final VampireEntity vampire,
      final ServerWorld world,
      final NightPhase phase,
      final Map<FurnitureKind, List<BlockPos>> furniture,
      final int ticks) {
    if (phase != NightPhase.GATHER || CourtHead.own(vampire).isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(
        FurniturePick.nearest(
                furniture.getOrDefault(FurnitureKind.SEAT, List.of()),
                Vec3d.ofBottomCenter(vampire.homeLife().home().orElse(vampire.getBlockPos())),
                spot -> FurnitureUse.seatFree(world, spot))
            .<HouseholdTask>map(seat -> new SitTask(vampire, world, seat, ticks))
            .orElseGet(() -> new StandTask(vampire, ticks)));
  }

  public static Optional<HouseholdTask> attend(
      final VampireEntity vampire, final NightPhase phase, final long now, final int ticks) {
    if (!phase.awake()) {
      return Optional.empty();
    }
    return CourtHead.over(vampire).flatMap(court -> attend(vampire, court, phase, now, ticks));
  }

  public static Conversation.Standing standing(
      final VampireEntity opener, final VampireEntity partner) {
    return Conversation.Standing.of(
        CourtHead.own(opener).isPresent(), CourtHead.own(partner).isPresent());
  }

  public static int rebukeChance(final VampireEntity opener, final VampireEntity partner) {
    return CourtHead.own(opener)
        .or(() -> CourtHead.own(partner))
        .map(StageCourt::rebukeChance)
        .orElse(0);
  }

  private static Optional<HouseholdTask> attend(
      final VampireEntity vampire,
      final CourtHead court,
      final NightPhase phase,
      final long now,
      final int ticks) {
    final StageCourt rules = court.court();
    if (phase == NightPhase.GATHER) {
      return Optional.of(
          new CourtTask(vampire, court.head(), rules.gatherReach(), ticks, rules.approachTicks()));
    }
    if (!Attendance.attends(
        vampire.getUuid(),
        court.housemates().stream().map(VampireEntity::getUuid).toList(),
        Attendance.turn(now, rules.attendTicks()))) {
      return Optional.empty();
    }
    return Optional.of(
        new CourtTask(
            vampire,
            court.head(),
            rules.attendReach(),
            Attendance.ticksLeft(now, rules.attendTicks()),
            rules.approachTicks()));
  }
}
