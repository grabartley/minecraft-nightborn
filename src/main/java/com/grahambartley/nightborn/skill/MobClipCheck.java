package com.grahambartley.nightborn.skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public final class MobClipCheck {

  private MobClipCheck() {}

  public static List<String> problems(
      final Map<Identifier, Skill> skills,
      final Map<Identifier, SkillBranch> branches,
      final SkillTree tree,
      final String rig,
      final Set<String> clips) {
    final List<String> problems = new ArrayList<>();
    for (final Map.Entry<Identifier, Skill> entry : new TreeMap<>(skills).entrySet()) {
      final Skill skill = entry.getValue();
      final SkillBranch branch = branches.get(skill.branch());
      final Optional<MobPowerUse> mob = skill.power().flatMap(SkillPower::mob);
      if (branch == null || branch.tree() != tree || mob.isEmpty()) {
        continue;
      }
      Stream.concat(
              Stream.of(mob.get().tellClip()), skill.power().flatMap(SkillPower::clip).stream())
          .distinct()
          .filter(clip -> !clip.isEmpty() && !clips.contains(clip))
          .forEach(
              clip ->
                  problems.add(
                      entry.getKey()
                          + " plays "
                          + clip
                          + ", which the "
                          + rig
                          + " rig does not have"));
    }
    return problems;
  }
}
