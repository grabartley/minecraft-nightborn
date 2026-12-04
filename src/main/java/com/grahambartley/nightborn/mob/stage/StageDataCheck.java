package com.grahambartley.nightborn.mob.stage;

import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillBranch;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.util.Identifier;

public final class StageDataCheck {

  private StageDataCheck() {}

  public static List<String> problems(
      final Map<Identifier, VampireStage> stages,
      final Map<Identifier, Skill> vampireSkills,
      final Map<Identifier, SkillBranch> branches) {
    final List<String> problems = new ArrayList<>();
    if (stages.isEmpty()) {
      problems.add("there are no vampire stages");
    } else if (stages.values().stream().allMatch(stage -> stage.weight() == 0)) {
      problems.add("no vampire stage has any weight");
    }
    if (!stages.isEmpty() && stages.values().stream().noneMatch(s -> s.age().isPresent())) {
      problems.add("no vampire stage is open to players");
    }
    new TreeMap<>(stages)
        .forEach(
            (id, stage) -> {
              new TreeMap<>(stage.skills().weights())
                  .keySet()
                  .forEach(
                      skill -> {
                        if (!vampireSkills.containsKey(skill)) {
                          problems.add(id + " weighs " + skill + ", which is not a vampire skill");
                        }
                      });
              stage.skills().opening().stream()
                  .filter(skill -> !vampireSkills.containsKey(skill))
                  .forEach(
                      skill ->
                          problems.add(
                              id + " opens with " + skill + ", which is not a vampire skill"));
              if (stage.age().isPresent()
                  && stage.skills().points().isEmpty()
                  && stage.skills().count().getMax() == 0
                  && !stage.skills().every()) {
                problems.add(id + " is a stage players reach but gives its vampire mobs no skills");
              }
              if (stage.skills().points().isPresent()
                  && stage.skills().powerWeight() == 0
                  && stage.skills().otherWeight() == 0
                  && stage.skills().weights().values().stream().allMatch(w -> w == 0)) {
                problems.add(id + " spends points but weighs every skill at 0");
              }
              final var buyable = SkillSpend.buyable(vampireSkills, branches);
              stage.skills().opening().stream()
                  .filter(vampireSkills::containsKey)
                  .filter(skill -> !buyable.containsKey(skill))
                  .forEach(
                      skill ->
                          problems.add(id + " opens with " + skill + ", which mobs never buy"));
              if (stage.skills().points().isPresent() && stage.skills().count().getMax() > 0) {
                problems.add(
                    id + " sets both a skill count and skill points, and only points count");
              }
              final int open =
                  SkillPicks.forStage(
                          vampireSkills,
                          branches,
                          stage.skills(),
                          skill -> StageGate.open(StageGate.needed(stages, skill), stage.rank()))
                      .size();
              if (!stage.skills().every() && stage.skills().count().getMax() >= open && open > 0) {
                problems.add(id + " may want every vampire skill, which only the Eldest has");
              }
            });
    new TreeMap<>(vampireSkills)
        .forEach(
            (id, skill) ->
                skill
                    .stage()
                    .filter(stage -> !stages.containsKey(stage))
                    .ifPresent(stage -> problems.add(id + " needs unknown stage " + stage)));
    return problems;
  }
}
