package com.grahambartley.nightborn.balance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleSupplier;
import net.minecraft.util.Identifier;

public final class SkillPlan {

  public static final int LINES = 2;

  public record Option(Identifier skill, Identifier branch, boolean core, int nextCost) {}

  private SkillPlan() {}

  public static List<Identifier> lines(
      final List<Identifier> available, final DoubleSupplier rolls) {
    final List<Identifier> left = new ArrayList<>(available);
    left.sort(Comparator.comparing(Identifier::toString));
    final List<Identifier> chosen = new ArrayList<>();
    while (chosen.size() < LINES && !left.isEmpty()) {
      final int pick = Math.min(left.size() - 1, (int) (rolls.getAsDouble() * left.size()));
      chosen.add(left.remove(pick));
    }
    return chosen;
  }

  public static List<Identifier> order(final List<Option> options, final Set<Identifier> lines) {
    return options.stream()
        .filter(option -> option.core() || lines.contains(option.branch()))
        .sorted(
            Comparator.comparing((Option option) -> !option.core())
                .thenComparingInt(Option::nextCost)
                .thenComparing(option -> option.skill().toString()))
        .map(Option::skill)
        .toList();
  }
}
