package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.balance.Roster.Kind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

public record Matchup(Roster vampires, Roster hunters, int size, Scene scene) {

  public static final List<Integer> OPEN_SIZES = List.of(1, 3, 5);
  public static final List<Integer> SCENE_SIZES = List.of(1, 3);
  public static final List<int[]> CROSS_TIERS =
      List.of(
          new int[] {0, 1},
          new int[] {1, 0},
          new int[] {1, 2},
          new int[] {2, 1},
          new int[] {2, 3},
          new int[] {3, 2},
          new int[] {3, 0},
          new int[] {0, 3});

  static final int ANCIENT = 3;
  static final int MASTER = 3;

  public static final List<Matchup> ALL = all();

  private static List<Matchup> all() {
    final List<Matchup> all = new ArrayList<>();
    for (int tier = 0; tier < Tier.STAGES.size(); tier++) {
      for (final int size : OPEN_SIZES) {
        all.add(pair(tier, tier, size, Scene.OPEN));
      }
    }
    all.add(new Matchup(Roster.of(Kind.VAMPIRE_LORD), Roster.of(Kind.GUILD_MASTER), 1));
    all.add(
        new Matchup(
            Roster.of(Kind.VAMPIRE_LORD), Roster.ledBy(Kind.HUNTER, Tier.rank(MASTER), 4), 1));
    all.add(
        new Matchup(
            Roster.of(Kind.VAMPIRE_LORD), Roster.player(Kind.HUNTER, Tier.rank(MASTER)), 1));
    all.add(
        new Matchup(Roster.of(Kind.VAMPIRE, Tier.stage(ANCIENT)), Roster.of(Kind.RAID_LEADER), 1));
    all.add(new Matchup(Roster.of(Kind.VAMPIRE), Roster.of(Kind.HUNTER), 5));
    for (final Scene scene : List.of(Scene.PREPARED, Scene.HOUSE, Scene.SUNLIGHT)) {
      for (int tier = 0; tier < Tier.STAGES.size(); tier++) {
        for (final int size : SCENE_SIZES) {
          all.add(pair(tier, tier, size, scene));
        }
      }
    }
    for (final int[] tiers : CROSS_TIERS) {
      all.add(pair(tiers[0], tiers[1], 1, Scene.OPEN));
    }
    for (int tier = 0; tier < Tier.STAGES.size(); tier++) {
      all.add(
          new Matchup(
              Roster.player(Kind.VAMPIRE, Tier.stage(tier)),
              Roster.of(Kind.HUNTER, Tier.rank(tier)),
              1,
              Scene.OPEN));
      all.add(
          new Matchup(
              Roster.of(Kind.VAMPIRE, Tier.stage(tier)),
              Roster.player(Kind.HUNTER, Tier.rank(tier)),
              1,
              Scene.OPEN));
    }
    for (int tier = 0; tier < Tier.STAGES.size(); tier++) {
      all.add(
          new Matchup(
              Roster.player(Kind.VAMPIRE, Tier.stage(tier)),
              Roster.player(Kind.HUNTER, Tier.rank(tier)),
              1,
              Scene.OPEN));
    }
    return List.copyOf(all);
  }

  public Matchup(final Roster vampires, final Roster hunters, final int size) {
    this(vampires, hunters, size, Scene.OPEN);
  }

  private static Matchup pair(final int stage, final int rank, final int size, final Scene scene) {
    return new Matchup(
        Roster.of(Kind.VAMPIRE, Tier.stage(stage)),
        Roster.of(Kind.HUNTER, Tier.rank(rank)),
        size,
        scene);
  }

  public static List<Matchup> chosen(final String keys) {
    if (keys == null || keys.isBlank()) {
      return ALL;
    }
    final Set<String> wanted = Set.of(keys.split(","));
    return ALL.stream().filter(matchup -> wanted.contains(matchup.key())).toList();
  }

  public String key() {
    final String key = vampires.key() + "-" + hunters.key() + "-" + size;
    return scene == Scene.OPEN ? key : key + "-" + scene.label();
  }

  public boolean npcOnly() {
    return !vampires.playerLike() && !hunters.playerLike();
  }

  public boolean lordAgainstARaid() {
    return vampires.kind() == Kind.VAMPIRE_LORD && hunters.led();
  }

  public boolean lordAgainstAPlayer() {
    return vampires.kind() == Kind.VAMPIRE_LORD && hunters.playerLike();
  }

  public boolean playerDuel() {
    return vampires.playerLike() && hunters.playerLike();
  }

  public Optional<Side> playerSide() {
    if (playerDuel()) {
      return Optional.empty();
    }
    if (vampires.playerLike()) {
      return Optional.of(Side.VAMPIRES);
    }
    return hunters.playerLike() ? Optional.of(Side.HUNTERS) : Optional.empty();
  }

  public OptionalInt tierGap() {
    final OptionalInt vampire = vampires.tier();
    final OptionalInt hunter = hunters.tier();
    return vampire.isPresent() && hunter.isPresent()
        ? OptionalInt.of(vampire.getAsInt() - hunter.getAsInt())
        : OptionalInt.empty();
  }

  public boolean sameTier() {
    return tierGap().orElse(-1) == 0;
  }

  public boolean sameTierNpc(final Scene where, final int teamSize) {
    return npcOnly() && sameTier() && scene == where && size == teamSize;
  }

  public boolean crossTier() {
    return npcOnly() && tierGap().isPresent() && tierGap().getAsInt() != 0;
  }
}
