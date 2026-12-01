package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.household.Conversation;
import com.grahambartley.nightborn.mob.household.FurnitureKind;
import com.grahambartley.nightborn.mob.household.FurniturePick;
import com.grahambartley.nightborn.mob.household.FurnitureUse;
import com.grahambartley.nightborn.mob.household.HouseholdPlanner;
import com.grahambartley.nightborn.mob.household.HouseholdTask;
import com.grahambartley.nightborn.mob.household.NightPhase;
import com.grahambartley.nightborn.mob.household.SitTask;
import com.grahambartley.nightborn.mob.household.StandTask;
import com.grahambartley.nightborn.mob.stage.StageCourt;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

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
                vampire.getPos(),
                spot -> FurnitureUse.seatFree(world, spot))
            .<HouseholdTask>map(seat -> new SitTask(vampire, world, seat, ticks))
            .orElseGet(() -> new StandTask(vampire, ticks)));
  }

  public static Optional<HouseholdTask> attend(
      final VampireEntity vampire, final NightPhase phase, final long now, final int ticks) {
    if (!phase.awake()) {
      return Optional.empty();
    }
    return CourtHead.over(vampire)
        .flatMap(
            court -> {
              final StageCourt rules = court.court();
              if (phase == NightPhase.GATHER) {
                return Optional.of(
                    new CourtTask(vampire, court.head(), rules.gatherReach(), ticks));
              }
              final List<UUID> attendants =
                  court.housemates().stream()
                      .filter(HouseholdPlanner::calm)
                      .map(VampireEntity::getUuid)
                      .toList();
              return Attendance.attends(
                      vampire.getUuid(), attendants, Attendance.turn(now, rules.attendTicks()))
                  ? Optional.of(
                      new CourtTask(
                          vampire,
                          court.head(),
                          rules.attendReach(),
                          Attendance.ticksLeft(now, rules.attendTicks())))
                  : Optional.empty();
            });
  }

  public static Conversation.Standing standing(
      final VampireEntity opener, final VampireEntity partner) {
    if (CourtHead.own(opener).isPresent()) {
      return Conversation.Standing.OPENER_LEADS;
    }
    return CourtHead.own(partner).isPresent()
        ? Conversation.Standing.PARTNER_LEADS
        : Conversation.Standing.EQUALS;
  }

  public static int rebukeChance(final VampireEntity opener, final VampireEntity partner) {
    return CourtHead.own(opener)
        .or(() -> CourtHead.own(partner))
        .map(StageCourt::rebukeChance)
        .orElse(0);
  }
}
