package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.home.Housemates;
import com.grahambartley.nightborn.mob.stage.StageCourt;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.structure.HouseholdRecord;
import com.grahambartley.nightborn.structure.HouseholdRoll;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.GlobalPos;

public record CourtHead(VampireEntity head, StageCourt court) {

  public static Optional<StageCourt> own(final VampireEntity vampire) {
    final Optional<StageCourt> court = vampire.stage().court();
    return Leadership.leads(
            vampire.householdTie().head(),
            court.isPresent(),
            vampire.householdTie().lord().isPresent())
        ? court
        : Optional.empty();
  }

  public static HouseholdRecord record(final VampireEntity vampire) {
    if (!(vampire.getWorld() instanceof ServerWorld world)
        || vampire.householdTie().lord().isPresent()) {
      return HouseholdRecord.NONE;
    }
    return vampire
        .homeLife()
        .home()
        .map(
            home ->
                HouseholdRoll.get(world.getServer())
                    .record(GlobalPos.create(world.getRegistryKey(), home)))
        .orElse(HouseholdRecord.NONE);
  }

  public static Optional<UUID> courtOf(final VampireEntity member) {
    return record(member).court().filter(head -> !head.equals(member.getUuid()));
  }

  public static Optional<CourtHead> over(final VampireEntity member) {
    return courtOf(member)
        .flatMap(id -> loaded(member, id))
        .flatMap(head -> own(head).map(court -> new CourtHead(head, court)))
        .filter(
            court ->
                Leadership.led(
                    Housemates.share(member.homeLife().home(), court.head().homeLife().home()),
                    member.householdTie().lord().isPresent(),
                    member.squaredDistanceTo(court.head()),
                    homeRadius()));
  }

  public List<VampireEntity> housemates() {
    return record(head).courtiers().stream()
        .flatMap(id -> loaded(head, id).stream())
        .filter(
            mate ->
                Leadership.led(
                    Housemates.share(head.homeLife().home(), mate.homeLife().home()),
                    mate.householdTie().lord().isPresent(),
                    mate.squaredDistanceTo(head),
                    homeRadius()))
        .toList();
  }

  private static Optional<VampireEntity> loaded(final VampireEntity near, final UUID id) {
    return near.getWorld() instanceof ServerWorld world
            && world.getEntity(id) instanceof VampireEntity found
            && found.isAlive()
        ? Optional.of(found)
        : Optional.empty();
  }

  private static int homeRadius() {
    return ServerConfigService.current().mobs().vampireHomeRadius();
  }
}
