package com.grahambartley.nightborn.guild;

import java.util.Comparator;
import java.util.List;

public final class StakeFinisher {

  public record Candidate(int id, double distanceSquared, boolean engaged) {}

  private StakeFinisher() {}

  public static boolean chosen(final Candidate self, final List<Candidate> others) {
    return others.stream()
        .noneMatch(
            other ->
                other.engaged()
                    && other.id() != self.id()
                    && Comparator.comparingDouble(Candidate::distanceSquared)
                            .thenComparingInt(Candidate::id)
                            .compare(other, self)
                        < 0);
  }
}
