package com.grahambartley.nightborn.skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public final class MobClipCheck {

  private MobClipCheck() {}

  public static List<String> problems(
      final Map<Identifier, Skill> skills,
      final Map<Identifier, SkillBranch> branches,
      final Function<Identifier, Optional<Set<String>>> rigClips) {
    final List<String> problems = new ArrayList<>();
    for (final Map.Entry<Identifier, Skill> entry : new TreeMap<>(skills).entrySet()) {
      final Skill skill = entry.getValue();
      final SkillBranch branch = branches.get(skill.branch());
      final Optional<MobPowerUse> mob = skill.power().flatMap(SkillPower::mob);
      if (branch == null || mob.isEmpty()) {
        continue;
      }
      if (branch.rigs().isEmpty()) {
        problems.add(entry.getKey() + " is used by mobs, but its branch names no rig");
        continue;
      }
      final List<String> played =
          Stream.concat(
                  Stream.of(mob.get().tellClip()), skill.power().flatMap(SkillPower::clip).stream())
              .distinct()
              .filter(clip -> !clip.isEmpty())
              .toList();
      for (final Identifier rig : branch.rigs()) {
        final Optional<Set<String>> clips = rigClips.apply(rig);
        if (clips.isEmpty()) {
          problems.add(entry.getKey() + " plays on the " + rig + " rig, which has no clips");
          continue;
        }
        played.stream()
            .filter(clip -> !clips.get().contains(clip))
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
    }
    return problems;
  }
}
