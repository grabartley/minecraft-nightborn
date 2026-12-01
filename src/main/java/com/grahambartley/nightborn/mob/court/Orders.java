package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.core.Lots;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class Orders {

  public record Member(UUID id, int blood, boolean hungry) {}

  private Orders() {}

  public static List<UUID> sendOut(
      final List<Member> free, final int household, final int away, final int keepHome) {
    final int mayGo = household == 0 ? 0 : Math.max(1, household - keepHome);
    final int spare = Math.max(0, mayGo - away);
    return free.stream()
        .filter(Member::hungry)
        .sorted(Comparator.comparingInt(Member::blood).thenComparing(Member::id))
        .limit(spare)
        .map(Member::id)
        .toList();
  }

  public static List<UUID> escorts(final Collection<UUID> free, final int count, final long night) {
    return Lots.order(free, night).stream().limit(Math.max(0, count)).toList();
  }
}
