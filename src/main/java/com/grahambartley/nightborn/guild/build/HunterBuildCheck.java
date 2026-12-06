package com.grahambartley.nightborn.guild.build;

import com.grahambartley.nightborn.guild.raiding.RaidLeader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.util.Identifier;

public final class HunterBuildCheck {

  private HunterBuildCheck() {}

  public static List<String> problems(
      final HunterBuild build,
      final Set<Identifier> ranks,
      final Set<Identifier> skills,
      final Set<Identifier> paths,
      final Set<Identifier> kits) {
    final List<String> problems = new ArrayList<>();
    if (build.rankWeights().values().stream().allMatch(weight -> weight <= 0)) {
      problems.add("no rank has a weight above zero");
    }
    if (build.coreWeight() <= 0 && build.pathWeight() <= 0) {
      problems.add(
          "the core and path weights are both zero, so only leaned-toward skills are bought");
    }
    unknown(build.rankWeights().keySet(), ranks, "rank weight names", "rank", problems);
    unknown(build.thinkTicks().keySet(), ranks, "think ticks name", "rank", problems);
    unknown(build.sharpness().keySet(), ranks, "sharpness name", "rank", problems);
    unknown(build.kitLeanings().keySet(), kits, "kit leanings name", "kit", problems);
    unknown(build.crucifixes().keySet(), ranks, "crucifixes name", "rank", problems);
    unknown(Set.copyOf(build.masterPaths()), paths, "master paths name", "path", problems);
    unknown(build.kitDispositions().keySet(), kits, "kit dispositions name", "kit", problems);
    if (build.masterKits().values().stream().allMatch(weight -> weight <= 0)) {
      problems.add("no Guild Master kit has a weight above zero, so Guild Masters fight unarmed");
    }
    unknown(build.masterKits().keySet(), kits, "master kits name", "kit", problems);
    unknown(build.kitMinds().keySet(), kits, "kit minds name", "kit", problems);
    new TreeMap<>(build.kitLeanings())
        .forEach(
            (kit, leanings) ->
                unknown(leanings.keySet(), skills, kit + " leans toward", "skill", problems));
    return problems;
  }

  public static List<String> leaderProblems(
      final String owner,
      final RaidLeader leader,
      final Set<Identifier> ranks,
      final Set<Identifier> kits,
      final Set<Identifier> masterKits) {
    final List<String> problems = new ArrayList<>();
    unknown(Set.of(leader.rank()), ranks, owner + " leader names rank", "rank", problems);
    unknown(Set.of(leader.kit()), kits, owner + " leader names kit", "kit", problems);
    if (kits.contains(leader.kit()) && !masterKits.contains(leader.kit())) {
      problems.add(owner + " leader carries " + leader.kit() + ", which a Master never takes up");
    }
    return problems;
  }

  public static List<String> unknownRanks(
      final String owner, final Set<Identifier> named, final Set<Identifier> ranks) {
    final List<String> problems = new ArrayList<>();
    unknown(named, ranks, owner + " names rank", "rank", problems);
    return problems;
  }

  private static void unknown(
      final Set<Identifier> named,
      final Set<Identifier> known,
      final String where,
      final String kind,
      final List<String> problems) {
    new TreeSet<>(named)
        .stream()
            .filter(id -> !known.contains(id))
            .forEach(id -> problems.add(where + " " + id + ", which is not a " + kind));
  }
}
