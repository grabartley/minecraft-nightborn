package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.home.Housemates;
import com.grahambartley.nightborn.mob.stage.StageCourt;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.List;
import java.util.Optional;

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

  public static Optional<CourtHead> over(final VampireEntity member) {
    if (member.homeLife().home().isEmpty() || own(member).isPresent()) {
      return Optional.empty();
    }
    final int radius = homeRadius();
    return member
        .getWorld()
        .getEntitiesByClass(
            VampireEntity.class,
            member.getBoundingBox().expand(radius),
            head -> head != member && head.isAlive() && head.householdTie().head())
        .stream()
        .flatMap(
            head ->
                own(head)
                    .filter(
                        court ->
                            Leadership.led(
                                Housemates.share(member.homeLife().home(), head.homeLife().home()),
                                member.householdTie().lord().isPresent(),
                                member.squaredDistanceTo(head),
                                radius))
                    .map(court -> new CourtHead(head, court))
                    .stream())
        .findFirst();
  }

  public List<VampireEntity> housemates() {
    final int radius = homeRadius();
    return head.getWorld()
        .getEntitiesByClass(
            VampireEntity.class,
            head.getBoundingBox().expand(radius),
            mate ->
                mate != head
                    && mate.isAlive()
                    && Leadership.led(
                        Housemates.share(head.homeLife().home(), mate.homeLife().home()),
                        mate.householdTie().lord().isPresent(),
                        mate.squaredDistanceTo(head),
                        radius));
  }

  private static int homeRadius() {
    return ServerConfigService.current().mobs().vampireHomeRadius();
  }
}
