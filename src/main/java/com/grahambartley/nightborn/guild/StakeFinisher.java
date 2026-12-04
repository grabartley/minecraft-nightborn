package com.grahambartley.nightborn.guild;

import java.util.Comparator;
import java.util.List;

public final class StakeFinisher {

  public static final double SEARCH_REACH = 16.0;

  public record Candidate(int id, double distanceSquared) {}

  private StakeFinisher() {}

  public static boolean chosen(final Candidate self, final List<Candidate> others) {
    return others.stream()
        .noneMatch(
            other ->
                other.id() != self.id()
                    && Comparator.comparingDouble(Candidate::distanceSquared)
                            .thenComparingInt(Candidate::id)
                            .compare(other, self)
                        < 0);
  }
}
