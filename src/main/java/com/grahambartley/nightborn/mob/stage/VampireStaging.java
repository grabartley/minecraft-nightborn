package com.grahambartley.nightborn.mob.stage;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.age.AgeBody;
import com.grahambartley.nightborn.fight.FixedBodies;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.SkillAttributes;
import com.grahambartley.nightborn.skill.SkillBranch;
import com.grahambartley.nightborn.skill.SkillPurchase;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.Skills;
import com.grahambartley.nightborn.skill.TreeProgress;
import com.grahambartley.nightborn.vampire.BodyBases;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public final class VampireStaging {

  public static final Identifier NONE = Identifier.of(Nightborn.MOD_ID, "none");

  private VampireStaging() {}

  public static Identifier parse(final String saved) {
    final Identifier id = saved.isBlank() ? null : Identifier.tryParse(saved);
    return id == null ? NONE : id;
  }

  public static Identifier begin(
      final LivingEntity vampire,
      final DynamicRegistryManager registries,
      final Map<Identifier, Integer> odds,
      final Random random) {
    return become(
        vampire,
        registries,
        StageOdds.pick(VampireStages.stages(registries), odds, random.nextDouble()).orElse(NONE),
        random);
  }

  public static Identifier become(
      final LivingEntity vampire,
      final DynamicRegistryManager registries,
      final Identifier id,
      final Random random) {
    final VampireStage stage = VampireStages.stage(registries, id).orElse(VampireStage.PLAIN);
    SkillAttachment.set(vampire, SkillTree.VAMPIRE, skills(vampire, registries, stage, random));
    fit(vampire, stage);
    SkillAttributes.apply(vampire);
    vampire.setHealth(vampire.getMaxHealth());
    return id;
  }

  static TreeProgress skills(
      final LivingEntity vampire,
      final DynamicRegistryManager registries,
      final VampireStage stage,
      final Random random) {
    if (stage.skills().points().isPresent()) {
      final int from = vampire instanceof Staged staged ? staged.stageRank() : 0;
      return topUp(
          kept(SkillAttachment.get(vampire, SkillTree.VAMPIRE), from, stage.rank()),
          registries,
          stage,
          random);
    }
    final Map<Identifier, Skill> skills = Skills.allSkills(registries);
    final Map<Identifier, SkillBranch> branches = Skills.allBranches(registries);
    final Map<Identifier, Skill> open =
        SkillPicks.forStage(
            SkillPicks.ofTree(skills, branches, SkillTree.VAMPIRE),
            branches,
            stage.skills(),
            skill -> StageGate.open(StageGate.needed(registries, skill), stage.rank()));
    final List<Identifier> picks =
        stage.skills().every()
            ? SkillPicks.every(open)
            : SkillPicks.pick(
                open, stage.skills(), stage.skills().count().get(random), random::nextDouble);
    return learned(picks, skills, branches);
  }

  static TreeProgress kept(final TreeProgress held, final int fromRank, final int toRank) {
    return toRank < fromRank ? TreeProgress.EMPTY : held;
  }

  public static TreeProgress topUp(
      final TreeProgress held,
      final DynamicRegistryManager registries,
      final VampireStage stage,
      final Random random) {
    return topUp(
        held,
        Skills.allSkills(registries),
        Skills.allBranches(registries),
        stage,
        skill -> StageGate.open(StageGate.needed(registries, skill), stage.rank()),
        random::nextDouble);
  }

  static TreeProgress topUp(
      final TreeProgress held,
      final Map<Identifier, Skill> skills,
      final Map<Identifier, SkillBranch> branches,
      final VampireStage stage,
      final Predicate<Skill> reached,
      final DoubleSupplier rolls) {
    return stage
        .skills()
        .points()
        .map(
            points ->
                SkillSpend.spend(held, skills, branches, stage.skills(), points, reached, rolls))
        .orElse(held);
  }

  public static void refit(
      final LivingEntity vampire, final DynamicRegistryManager registries, final Identifier id) {
    VampireStages.stage(registries, id).ifPresent(stage -> fit(vampire, stage));
  }

  public static void reload(final VampireEntity vampire) {
    if (!vampire.getWorld().isClient()) {
      BodyBases.restore(
          vampire,
          () -> {
            topUpSaved(vampire);
            refit(vampire, vampire.getRegistryManager(), vampire.stageId());
          });
    }
  }

  private static void topUpSaved(final VampireEntity vampire) {
    final DynamicRegistryManager registries = vampire.getRegistryManager();
    VampireStages.stage(registries, vampire.stageId())
        .ifPresent(
            stage -> {
              final TreeProgress held = SkillAttachment.get(vampire, SkillTree.VAMPIRE);
              final TreeProgress topped = topUp(held, registries, stage, vampire.getRandom());
              if (!topped.equals(held)) {
                SkillAttachment.set(vampire, SkillTree.VAMPIRE, topped);
                SkillAttributes.apply(vampire);
              }
            });
  }

  static void fit(final LivingEntity vampire, final VampireStage stage) {
    StageStats.apply(vampire, stage.body());
    FixedBodies.apply(vampire, ServerConfigService.current().mobs());
    if (stage.age().isPresent()) {
      AgeBody.apply(vampire, stage.rank(), ServerConfigService.current());
    }
  }

  public static TreeProgress learned(
      final List<Identifier> picks,
      final Map<Identifier, Skill> skills,
      final Map<Identifier, SkillBranch> branches) {
    TreeProgress progress = TreeProgress.EMPTY;
    for (final Identifier id : picks) {
      final Skill skill = skills.get(id);
      progress =
          progress.buy(
              id, skill.nextCost(0), SkillPurchase.line(skill, branches.get(skill.branch())));
    }
    return progress.withEarned(progress.spent());
  }
}
