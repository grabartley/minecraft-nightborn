package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.guild.raiding.RaidArms;
import com.grahambartley.nightborn.guild.raiding.RaidingData;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.Skills;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class Fighters {

  private Fighters() {}

  static MobEntity spawn(
      final ServerWorld world, final Roster roster, final Vec3d at, final float yaw) {
    final MobEntity mob = type(roster).create(world);
    mob.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
    mob.setBodyYaw(yaw);
    mob.setHeadYaw(yaw);
    mob.initialize(
        world, world.getLocalDifficulty(BlockPos.ofFloored(at)), SpawnReason.NATURAL, null);
    roster
        .id()
        .map(Identifier::of)
        .ifPresent(
            id -> {
              if (mob instanceof VampireEntity vampire) {
                vampire.becomeStage(id);
              } else if (mob instanceof HunterEntity hunter) {
                hunter.rollFrom(Map.of(id, 1));
              }
            });
    if (roster.kind() == Roster.Kind.RAID_LEADER && mob instanceof HunterEntity hunter) {
      RaidingData.arms(world.getRegistryManager(), Identifier.of(Tier.stage(Matchup.ANCIENT)))
          .flatMap(RaidArms::leader)
          .ifPresent(
              leader -> {
                hunter.takeUp(leader.kit().toString());
                hunter.rollFrom(leader.rankOdds());
              });
    }
    mob.setPersistent();
    world.spawnEntity(mob);
    return mob;
  }

  static Set<String> tags(final LivingEntity fighter) {
    final Set<String> tags = new LinkedHashSet<>();
    if (fighter instanceof VampireEntity vampire) {
      tags.add(
          "vampire temperament "
              + vampire
                  .householdLife()
                  .temperamentId(fighter.getRegistryManager(), fighter.getRandom()::nextDouble));
    }
    if (fighter instanceof VampireEntity || Vampires.isVampire(fighter)) {
      skills(fighter, SkillTree.VAMPIRE, "vampire bloodline ", "vampire power ", tags);
      tags.add(SplitRows.pair(SplitRows.VAMPIRE_BLOODLINES, lines(fighter, SkillTree.VAMPIRE)));
    } else {
      tags.add(SplitRows.HUNTER_KIT + kit(fighter));
      tags.addAll(HandTags.of(fighter));
      skills(fighter, SkillTree.HUNTER, "hunter path ", "hunter skill ", tags);
      tags.add(SplitRows.pair(SplitRows.HUNTER_PATHS, lines(fighter, SkillTree.HUNTER)));
    }
    if (fighter instanceof BalancePlayer) {
      tags.add("player-like fighter");
    }
    return tags;
  }

  private static String kit(final LivingEntity fighter) {
    if (fighter instanceof HunterEntity hunter && !hunter.kit().isBlank()) {
      return hunter.kit();
    }
    if (fighter instanceof BalancePlayer player) {
      return "player " + player.kit();
    }
    return EntityType.getId(fighter.getType()).getPath();
  }

  private static Set<String> lines(final LivingEntity fighter, final SkillTree tree) {
    final Set<String> lines = new TreeSet<>();
    for (final Identifier id : SkillAttachment.get(fighter, tree).ownedInOrder()) {
      Skills.lineOf(fighter.getRegistryManager(), id).ifPresent(line -> lines.add(line.toString()));
    }
    return lines;
  }

  private static void skills(
      final LivingEntity fighter,
      final SkillTree tree,
      final String linePrefix,
      final String skillPrefix,
      final Set<String> tags) {
    final List<Identifier> owned = SkillAttachment.get(fighter, tree).ownedInOrder();
    if (owned.isEmpty()) {
      tags.add(skillPrefix + "none");
    }
    for (final Identifier id : owned) {
      final Skill skill = Skills.skill(fighter.getRegistryManager(), id);
      Skills.lineOf(fighter.getRegistryManager(), id)
          .ifPresent(line -> tags.add(linePrefix + line));
      if (skill != null && skill.power().isPresent()) {
        tags.add(skillPrefix + id);
      }
    }
  }

  private static EntityType<? extends MobEntity> type(final Roster roster) {
    return switch (roster.kind()) {
      case VAMPIRE -> NightbornMobs.VAMPIRE;
      case VAMPIRE_LORD -> NightbornMobs.VAMPIRE_LORD;
      case HUNTER, RAID_LEADER -> GuildMobs.HUNTER;
      case GUILD_MASTER -> GuildMobs.GUILD_MASTER;
    };
  }
}
