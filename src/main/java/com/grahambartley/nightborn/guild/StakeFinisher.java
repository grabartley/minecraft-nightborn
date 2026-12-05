package com.grahambartley.nightborn.guild;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class StakeFinisher {

  public record Candidate(
      int id, double distanceSquared, boolean underAttack, float health, boolean declined) {}

  private StakeFinisher() {}

  public static boolean chosen(final Candidate self, final List<Candidate> others) {
    final List<Candidate> all = new ArrayList<>(others.size() + 1);
    all.add(self);
    others.stream().filter(other -> other.id() != self.id()).forEach(all::add);
    return pick(all).map(picked -> picked.id() == self.id()).orElse(false);
  }

  public static Optional<Candidate> pick(final List<Candidate> candidates) {
    final List<Candidate> willing = candidates.stream().filter(each -> !each.declined()).toList();
    final List<Candidate> free = willing.stream().filter(each -> !each.underAttack()).toList();
    if (!free.isEmpty()) {
      return free.stream()
          .min(
              Comparator.comparingDouble(Candidate::distanceSquared)
                  .thenComparingInt(Candidate::id));
    }
    return willing.stream()
        .min(
            Comparator.comparingDouble((Candidate each) -> -each.health())
                .thenComparingInt(Candidate::id));
  }
}
