package com.grahambartley.nightborn.mob.stage;

import com.grahambartley.nightborn.mob.look.Weighted;
import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillBranch;
import com.grahambartley.nightborn.skill.SkillPower;
import com.grahambartley.nightborn.skill.SkillPurchase;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.TreeProgress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.util.Identifier;

public final class SkillSpend {

  private SkillSpend() {}

  public static TreeProgress spend(
      final TreeProgress start,
      final Map<Identifier, Skill> skills,
      final Map<Identifier, SkillBranch> branches,
      final StageSkills stage,
      final int points,
      final Predicate<Skill> reached,
      final DoubleSupplier rolls) {
    final Map<Identifier, Skill> tree = new TreeMap<>(buyable(skills, branches));
    final List<Identifier> lines = lines(start.lines(), tree, branches, rolls);
    TreeProgress progress = start.withEarned(Math.max(start.earned(), points));
    for (final Identifier id : opening(stage, tree, lines)) {
      progress = buyIfAllowed(progress, id, tree, branches, lines, reached);
    }
    while (true) {
      final TreeProgress current = progress;
      final List<Identifier> open =
          tree.keySet().stream()
              .filter(id -> allowed(current, id, tree, branches, lines, reached))
              .toList();
      final Optional<Identifier> next =
          Weighted.pick(open, id -> stage.weight(id, tree.get(id)), rolls.getAsDouble());
      if (next.isEmpty()) {
        return progress;
      }
      progress = buy(progress, next.get(), tree, branches);
    }
  }

  static Map<Identifier, Skill> buyable(
      final Map<Identifier, Skill> skills, final Map<Identifier, SkillBranch> branches) {
    final Map<Identifier, Skill> buyable = new TreeMap<>();
    skills.forEach(
        (id, skill) -> {
          final SkillBranch branch = branches.get(skill.branch());
          final boolean neverUsed = skill.power().filter(SkillPower::mobsNeverUse).isPresent();
          if (branch != null
              && branch.tree() == SkillTree.VAMPIRE
              && branch.learnable()
              && !neverUsed) {
            buyable.put(id, skill);
          }
        });
    return buyable;
  }

  static List<Identifier> lines(
      final List<Identifier> held,
      final Map<Identifier, Skill> tree,
      final Map<Identifier, SkillBranch> branches,
      final DoubleSupplier rolls) {
    final List<Identifier> chosen = new ArrayList<>(held);
    final List<Identifier> left =
        tree.values().stream()
            .map(Skill::branch)
            .distinct()
            .filter(id -> branches.get(id).line() && !chosen.contains(id))
            .sorted()
            .collect(Collectors.toCollection(ArrayList::new));
    while (chosen.size() < SkillPurchase.LINE_LIMIT && !left.isEmpty()) {
      final int pick = Math.min(left.size() - 1, (int) (rolls.getAsDouble() * left.size()));
      chosen.add(left.remove(pick));
    }
    return List.copyOf(chosen);
  }

  static List<Identifier> opening(
      final StageSkills stage, final Map<Identifier, Skill> tree, final List<Identifier> lines) {
    final List<Identifier> opening = new ArrayList<>(stage.opening());
    for (final Identifier line : lines) {
      tree.entrySet().stream()
          .filter(e -> e.getValue().branch().equals(line) && e.getValue().requires().isEmpty())
          .map(Map.Entry::getKey)
          .forEach(opening::add);
    }
    return opening;
  }

  static boolean allowed(
      final TreeProgress progress,
      final Identifier id,
      final Map<Identifier, Skill> tree,
      final Map<Identifier, SkillBranch> branches,
      final List<Identifier> lines,
      final Predicate<Skill> reached) {
    final Skill skill = tree.get(id);
    if (skill == null) {
      return false;
    }
    final SkillBranch branch = branches.get(skill.branch());
    if (branch.line() && !lines.contains(skill.branch())) {
      return false;
    }
    return SkillPurchase.check(
            true,
            progress,
            SkillTree.VAMPIRE,
            id,
            skill,
            branch,
            reached.test(skill),
            true)
        == SkillPurchase.Verdict.ALLOWED;
  }

  private static TreeProgress buyIfAllowed(
      final TreeProgress progress,
      final Identifier id,
      final Map<Identifier, Skill> tree,
      final Map<Identifier, SkillBranch> branches,
      final List<Identifier> lines,
      final Predicate<Skill> reached) {
    return allowed(progress, id, tree, branches, lines, reached)
        ? buy(progress, id, tree, branches)
        : progress;
  }

  private static TreeProgress buy(
      final TreeProgress progress,
      final Identifier id,
      final Map<Identifier, Skill> tree,
      final Map<Identifier, SkillBranch> branches) {
    final Skill skill = tree.get(id);
    return progress.buy(
        id,
        skill.nextCost(progress.rank(id)),
        SkillPurchase.line(skill, branches.get(skill.branch())));
  }
}
