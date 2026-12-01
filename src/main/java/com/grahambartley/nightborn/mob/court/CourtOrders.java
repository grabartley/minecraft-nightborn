package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.core.NightTime;
import com.grahambartley.nightborn.mob.BatEscort;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.home.NightRoutine;
import com.grahambartley.nightborn.mob.household.HouseholdPlanner;
import com.grahambartley.nightborn.mob.stage.StageCourt;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public final class CourtOrders {

  public static final int ORDER_TICKS = 20;

  private CourtOrders() {}

  public static void tick(final VampireEntity head) {
    final World world = head.getWorld();
    if (world.isClient()
        || head.age % ORDER_TICKS != 0
        || head.isSleeping()
        || head.homeLife().bedtime(head)
        || head.homeLife().out(head, head.hungry())
        || !NightTime.isNight(world.getDimension().hasFixedTime(), world.getTimeOfDay())) {
      return;
    }
    CourtHead.own(head).ifPresent(court -> order(head, court));
  }

  public static void escort(final VampireEntity head) {
    CourtHead.own(head)
        .ifPresent(
            court -> {
              final long night = NightRoutine.night(head.getWorld().getTimeOfDay());
              final Map<UUID, VampireEntity> free =
                  new CourtHead(head, court)
                      .housemates().stream()
                          .filter(HouseholdPlanner::calm)
                          .collect(Collectors.toMap(VampireEntity::getUuid, Function.identity()));
              for (final UUID chosen :
                  Orders.escorts(free.keySet(), court.escorts().get(head.getRandom()), night)) {
                final VampireEntity escort = free.get(chosen);
                escort.homeLife().sendOut(night);
                escort.householdLife().escort(head.getUuid(), night);
              }
            });
  }

  private static void order(final VampireEntity head, final StageCourt court) {
    final long night = NightRoutine.night(head.getWorld().getTimeOfDay());
    final List<VampireEntity> home =
        new CourtHead(head, court)
            .housemates().stream()
                .filter(mate -> !mate.homeLife().out(mate, mate.hungry()))
                .toList();
    final List<VampireEntity> free = home.stream().filter(HouseholdPlanner::calm).toList();
    final int household = CourtHead.record(head).courtiers().size();
    final Set<UUID> sent =
        Set.copyOf(
            Orders.sendOut(
                free.stream()
                    .map(
                        mate ->
                            new Orders.Member(
                                mate.getUuid(), BloodAttachment.get(mate), mate.hungry()))
                    .toList(),
                household,
                household - home.size(),
                court.keepHome()));
    for (final VampireEntity mate : free) {
      if (sent.contains(mate.getUuid())) {
        mate.homeLife().sendOut(night);
        mate.householdLife().orderedOut(night);
        if (head.getWorld() instanceof ServerWorld world) {
          BatEscort.gather(world, mate, ServerConfigService.current().mobs().batEscortChance());
        }
      } else {
        mate.homeLife().stayIn(night);
      }
    }
  }
}
