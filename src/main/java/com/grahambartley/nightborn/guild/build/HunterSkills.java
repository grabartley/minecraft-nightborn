package com.grahambartley.nightborn.guild.build;

import com.grahambartley.nightborn.age.StageRanks;
import com.grahambartley.nightborn.config.SkillSettings;
import com.grahambartley.nightborn.faction.OathAttachment;
import com.grahambartley.nightborn.guild.GuildData;
import com.grahambartley.nightborn.guild.HunterKit;
import com.grahambartley.nightborn.guild.KitChoice;
import com.grahambartley.nightborn.mob.brain.Mind;
import com.grahambartley.nightborn.mob.stage.StageGate;
import com.grahambartley.nightborn.rank.RankBody;
import com.grahambartley.nightborn.rank.RankLadder;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.SkillAttributes;
import com.grahambartley.nightborn.skill.SkillBranch;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.Skills;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public final class HunterSkills {

  private HunterSkills() {}

  public static boolean built(final LivingEntity mob) {
    return OathAttachment.get(mob).sworn();
  }

  public static Optional<Identifier> begin(
      final LivingEntity mob,
      final Map<Identifier, Integer> odds,
      final Optional<Identifier> fixedRank,
      final Optional<Identifier> wantedKit) {
    final DynamicRegistryManager registries = mob.getRegistryManager();
    final HunterBuild build = HunterBuilds.build(registries);
    final RankLadder ladder = RankLadder.of(registries);
    final Map<Identifier, HunterKit> kits = GuildData.kits(registries);
    final Random random = mob.getRandom();
    final int rank =
        RankRoll.choose(ladder, fixedRank, odds, build.rankWeights(), random.nextDouble());
    final int points =
        RankRoll.points(settings().rankNeeds(), rank, build.topRankSpread(), random.nextDouble());
    final List<Identifier> paths =
        PathPick.pick(
            Skills.allBranches(registries),
            SkillTree.HUNTER,
            KitChoice.leanings(kits, wantedKit),
            random::nextDouble);
    final Optional<Identifier> kit = kitFor(mob, wantedKit, paths.stream().findFirst(), rank);
    store(
        mob,
        HunterGrowth.begin(
            shop(mob, registries, build, ladder, kit), rank, points, paths, random::nextDouble));
    mob.setHealth(mob.getMaxHealth());
    return kit;
  }

  public static Optional<Identifier> kitFor(
      final LivingEntity mob,
      final Optional<Identifier> wantedKit,
      final Optional<Identifier> firstPath,
      final int rank) {
    final DynamicRegistryManager registries = mob.getRegistryManager();
    final Map<Identifier, HunterKit> kits = GuildData.kits(registries);
    final boolean master = RankLadder.of(registries).top(rank);
    return KitChoice.choose(
        kits,
        wantedKit,
        firstPath,
        master,
        master
            ? HunterBuilds.build(registries).masterKit(kits.keySet(), mob.getRandom().nextDouble())
            : Optional.empty());
  }

  public static void master(final LivingEntity mob, final Optional<Identifier> kit) {
    final DynamicRegistryManager registries = mob.getRegistryManager();
    final RankLadder ladder = RankLadder.of(registries);
    final HunterBuild build = HunterBuilds.build(registries);
    final HunterPurchases.Shop shop = shop(mob, registries, build, ladder, kit);
    store(
        mob,
        HunterGrowth.master(
            shop,
            ladder.size() - 1,
            PathPick.pick(
                shop.branches(),
                SkillTree.HUNTER,
                build.masterLeanings(),
                mob.getRandom()::nextDouble)));
    mob.setHealth(mob.getMaxHealth());
  }

  public static void earn(
      final LivingEntity mob, final float experience, final Optional<Identifier> kit) {
    if (!built(mob) || experience <= 0.0F) {
      return;
    }
    final DynamicRegistryManager registries = mob.getRegistryManager();
    final HunterPurchases.Shop shop =
        shop(mob, registries, HunterBuilds.build(registries), RankLadder.of(registries), kit);
    store(
        mob,
        HunterGrowth.grow(
            standing(mob),
            experience,
            shop,
            HunterGrowth.Curve.of(settings()),
            mob.getRandom()::nextDouble));
  }

  public static boolean trickle(final LivingEntity mob, final Optional<Identifier> kit) {
    final HunterBuild build = HunterBuilds.build(mob.getRegistryManager());
    if (!build.trickles(mob.age)) {
      return false;
    }
    earn(mob, build.trickleExperience(), kit);
    return true;
  }

  public static HunterGrowth.Standing standing(final LivingEntity mob) {
    return new HunterGrowth.Standing(
        OathAttachment.get(mob), SkillAttachment.get(mob, SkillTree.HUNTER));
  }

  public static Optional<Identifier> firstPath(final LivingEntity mob) {
    return SkillAttachment.get(mob, SkillTree.HUNTER).lines().stream().findFirst();
  }

  public static Optional<Identifier> rank(final LivingEntity mob) {
    return RankLadder.of(mob.getRegistryManager()).markOf(OathAttachment.get(mob));
  }

  public static Mind mind(
      final LivingEntity mob, final Optional<Identifier> rank, final Optional<Identifier> kit) {
    return HunterBuilds.build(mob.getRegistryManager()).mind(rank, kit);
  }

  public static HunterPurchases.Shop shop(
      final LivingEntity mob,
      final DynamicRegistryManager registries,
      final HunterBuild build,
      final RankLadder ladder,
      final Optional<Identifier> kit) {
    final Map<Identifier, SkillBranch> branches = Skills.allBranches(registries);
    final Map<Identifier, Skill> skills = Skills.allSkills(registries);
    final int stage = StageRanks.of(mob);
    return new HunterPurchases.Shop(
        skills,
        branches,
        ladder,
        skill -> StageGate.open(StageGate.needed(registries, skill), stage),
        id -> build.weight(kit, id, HunterPurchases.onPath(skills.get(id), branches)));
  }

  private static void store(final LivingEntity mob, final HunterGrowth.Standing standing) {
    OathAttachment.set(mob, standing.oath());
    SkillAttachment.set(mob, SkillTree.HUNTER, standing.progress());
    RankBody.apply(mob, settings());
    SkillAttributes.apply(mob);
  }

  private static SkillSettings settings() {
    return ServerConfigService.current().skills();
  }
}
