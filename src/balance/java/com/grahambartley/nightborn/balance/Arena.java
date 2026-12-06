package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.guild.raiding.RaidConduct;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.moment.Moments;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class Arena {

  static final int SPACING = 64;
  static final int RAID_EVERY_TICKS = 10;
  static final int FLOOR_Y = -61;

  private final ServerWorld world;
  private final Matchup matchup;
  private final BlockPos origin;
  private final int roundsWanted;
  private final int skill;
  private final List<RoundResult> results = new ArrayList<>();
  private final Map<Side, List<LivingEntity>> fighters = new EnumMap<>(Side.class);
  private final List<PlayerPilot> pilots = new ArrayList<>();
  private RoundWatch watch = new RoundWatch();
  private boolean open;
  private int ticks;
  private int fallenTicks;
  private int delayLeft;
  private boolean readying;

  Arena(
      final ServerWorld world,
      final Matchup matchup,
      final int index,
      final int roundsWanted,
      final int skill) {
    this.world = world;
    this.matchup = matchup;
    this.origin = new BlockPos(index * SPACING, FLOOR_Y, 0);
    this.roundsWanted = roundsWanted;
    this.skill = skill;
  }

  Matchup matchup() {
    return matchup;
  }

  List<RoundResult> results() {
    return results;
  }

  boolean done() {
    return results.size() >= roundsWanted;
  }

  boolean isOpen() {
    return open;
  }

  void open() {
    final int minX = (origin.getX() + SceneLayout.MIN_X - 2) >> 4;
    final int maxX = (origin.getX() + SceneLayout.MAX_X + 2) >> 4;
    final int minZ = (origin.getZ() + SceneLayout.MIN_Z - 2) >> 4;
    final int maxZ = (origin.getZ() + SceneLayout.MAX_Z + 2) >> 4;
    for (int x = minX; x <= maxX; x++) {
      for (int z = minZ; z <= maxZ; z++) {
        world.setChunkForced(x, z, true);
      }
    }
    open = true;
    startRound();
  }

  Optional<Side> sideOf(final Entity entity) {
    for (final Map.Entry<Side, List<LivingEntity>> team : fighters.entrySet()) {
      if (team.getValue().contains(entity)) {
        return Optional.of(team.getKey());
      }
    }
    return Optional.empty();
  }

  void tick() {
    if (!open || done()) {
      return;
    }
    pilots.forEach(pilot -> pilot.tick(foesOf(pilot.player())));
    if (readying) {
      if (pilots.stream().noneMatch(pilot -> Moments.locked(pilot.player()))) {
        readying = false;
        pilots.forEach(pilot -> PlayerFighters.ready(pilot.player()));
        arrive();
      }
      return;
    }
    if (delayLeft > 0) {
      if (--delayLeft == 0) {
        fighters.put(Side.VAMPIRES, team(matchup.vampires(), Side.VAMPIRES));
      }
      return;
    }
    ticks++;
    if (ticks % RAID_EVERY_TICKS == 0) {
      fighters.getOrDefault(Side.HUNTERS, List.of()).stream()
          .filter(HunterEntity.class::isInstance)
          .map(HunterEntity.class::cast)
          .filter(this::present)
          .forEach(this::raid);
    }
    watch.sample(fighters, this::targetOf, ticks);
    final int vampiresStanding = standing(Side.VAMPIRES);
    fallenTicks = RoundRule.fallenTicks(fallenTicks, vampiresStanding);
    final RoundRule.Verdict verdict =
        RoundRule.judge(
            new RoundRule.Count(alive(Side.VAMPIRES), alive(Side.HUNTERS)), fallenTicks, ticks);
    if (verdict.over()) {
      finish(verdict);
    }
  }

  void hurt(
      final LivingEntity victim,
      final DamageSource source,
      final float taken,
      final boolean heldBefore) {
    final Optional<Side> victimSide = sideOf(victim);
    if (victimSide.isPresent() && source != null) {
      final Optional<Side> attacker =
          source.getAttacker() == null ? Optional.empty() : sideOf(source.getAttacker());
      watch.hurt(victimSide.get(), attacker, source, taken, heldBefore);
    }
  }

  void cast(final LivingEntity caster, final String power) {
    sideOf(caster).ifPresent(side -> watch.cast(side, power));
  }

  void used(final LivingEntity user, final String gear) {
    sideOf(user).ifPresent(side -> watch.used(side, gear));
  }

  void staked(final LivingEntity vampire) {
    if (sideOf(vampire).filter(side -> side == Side.VAMPIRES).isPresent()) {
      watch.staked(ticks);
    }
  }

  void close() {
    clear();
    open = false;
  }

  private void finish(final RoundRule.Verdict verdict) {
    final Map<Side, Set<String>> tags = new EnumMap<>(Side.class);
    final Map<Side, Tally.Blows> blows = new EnumMap<>(Side.class);
    for (final Side side : Side.values()) {
      tags.put(side, tags(side));
      blows.put(side, watch.tally().of(side));
    }
    results.add(
        new RoundResult(
            matchup.key(),
            verdict.winner(),
            ticks,
            blows,
            tags,
            watch.downs(),
            watch.stats(),
            verdict
                .winner()
                .map(side -> RoundWatch.healthLeft(fighters.getOrDefault(side, List.of())))
                .orElse(OptionalDouble.empty())));
    clear();
    if (!done()) {
      startRound();
    }
  }

  private void startRound() {
    SceneBuilder.build(world, origin, matchup.scene());
    watch = new RoundWatch();
    ticks = 0;
    fallenTicks = 0;
    delayLeft = 0;
    fighters.put(
        Side.HUNTERS,
        matchup.hunters().playerLike() ? team(matchup.hunters(), Side.HUNTERS) : List.of());
    fighters.put(
        Side.VAMPIRES,
        matchup.vampires().playerLike() ? team(matchup.vampires(), Side.VAMPIRES) : List.of());
    readying = true;
  }

  private void arrive() {
    if (!matchup.hunters().playerLike()) {
      fighters.put(Side.HUNTERS, team(matchup.hunters(), Side.HUNTERS));
    }
    if (!matchup.vampires().playerLike()) {
      delayLeft = matchup.scene().vampireDelayTicks();
      if (delayLeft == 0) {
        fighters.put(Side.VAMPIRES, team(matchup.vampires(), Side.VAMPIRES));
      }
    }
  }

  private List<LivingEntity> team(final Roster roster, final Side side) {
    final List<LivingEntity> team = new ArrayList<>();
    final Scene scene = matchup.scene();
    final SceneLayout.Home home = SceneLayout.home(scene);
    final int size = roster.size(matchup.size());
    for (int i = 0; i < size; i++) {
      final SceneLayout.Spot spot =
          side == Side.VAMPIRES
              ? SceneLayout.vampireSpot(scene, i, size)
              : SceneLayout.hunterSpot(scene, i, size);
      final float yaw = side == Side.VAMPIRES ? SceneLayout.vampireYaw() : SceneLayout.hunterYaw();
      final Vec3d at = new Vec3d(origin.getX() + spot.x(), FLOOR_Y + 1, origin.getZ() + spot.z());
      final LivingEntity fighter;
      if (roster.playerLike()) {
        final BalancePlayer player = PlayerFighters.spawn(world, roster, at, yaw);
        pilots.add(new PlayerPilot(player, skill));
        fighter = player;
      } else {
        final MobEntity mob = Fighters.spawn(world, roster.at(i), at, yaw);
        if (mob instanceof VampireEntity vampire) {
          vampire.settleAt(origin.add(home.x(), home.y(), home.z()));
        }
        if (mob instanceof HunterEntity hunter) {
          raid(hunter);
        }
        fighter = mob;
      }
      team.add(fighter);
    }
    return team;
  }

  private void raid(final HunterEntity hunter) {
    SceneLayout.sentTo(matchup.scene())
        .ifPresent(
            place ->
                RaidConduct.pursue(
                    hunter,
                    Optional.of(origin.add(place.x(), place.y(), place.z())),
                    () -> null,
                    ServerConfigService.current().parties().raidChase()));
  }

  private List<LivingEntity> foesOf(final LivingEntity fighter) {
    return sideOf(fighter)
        .map(side -> fighters.getOrDefault(side.other(), List.of()))
        .orElse(List.of());
  }

  private Optional<LivingEntity> targetOf(final LivingEntity fighter) {
    if (fighter instanceof MobEntity mob) {
      return Optional.ofNullable(mob.getTarget());
    }
    return pilots.stream()
        .filter(pilot -> pilot.player() == fighter)
        .findFirst()
        .flatMap(PlayerPilot::target);
  }

  private int alive(final Side side) {
    return (int) fighters.getOrDefault(side, List.of()).stream().filter(this::present).count();
  }

  private int standing(final Side side) {
    return (int)
        fighters.getOrDefault(side, List.of()).stream()
            .filter(fighter -> present(fighter) && !Downed.helpless(fighter))
            .count();
  }

  private boolean present(final LivingEntity fighter) {
    return fighter.isAlive()
        && !fighter.isRemoved()
        && SceneBuilder.bounds(origin).contains(fighter.getPos());
  }

  private Set<String> tags(final Side side) {
    final Set<String> tags = new LinkedHashSet<>();
    fighters.getOrDefault(side, List.of()).forEach(fighter -> tags.addAll(Fighters.tags(fighter)));
    return tags;
  }

  private void clear() {
    ShotSweep.sweep(world.iterateEntities(), fighterIds());
    for (final PlayerPilot pilot : pilots) {
      PlayerFighters.leave(pilot.player());
    }
    pilots.clear();
    ArenaClearance.clear(world, SceneBuilder.bounds(origin).expand(8.0), allFighters());
    fighters.clear();
  }

  Set<UUID> fighterIds() {
    final Set<UUID> fought = new HashSet<>();
    allFighters().forEach(fighter -> fought.add(fighter.getUuid()));
    pilots.forEach(pilot -> fought.add(pilot.player().getUuid()));
    return fought;
  }

  private List<LivingEntity> allFighters() {
    return fighters.values().stream().flatMap(List::stream).toList();
  }

  int roundsDone() {
    return results.size();
  }

  int roundsWanted() {
    return roundsWanted;
  }
}
