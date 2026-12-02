package com.grahambartley.nightborn.skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    new TreeMap<>(skills)
        .forEach(
            (id, skill) -> {
              final SkillBranch branch = branches.get(skill.branch());
              if (branch == null || branch.tree() != tree) {
                return;
              }
              skill
                  .power()
                  .ifPresent(
                      power ->
                          power
                              .mob()
                              .ifPresent(
                                  mob ->
                                      Stream.concat(
                                              Stream.of(mob.tellClip()), power.clip().stream())
                                          .distinct()
                                          .filter(clip -> !clip.isEmpty())
                                          .filter(clip -> !clips.contains(clip))
                                          .forEach(
                                              clip ->
                                                  problems.add(
                                                      id
                                                          + " plays "
                                                          + clip
                                                          + ", which the "
                                                          + rig
                                                          + " rig does not have"))));
            });
    return problems;
  }
}
