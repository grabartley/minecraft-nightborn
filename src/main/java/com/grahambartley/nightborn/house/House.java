package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.duel.Challenges;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.GlobalPos;

public record House(
    UUID lord,
    List<GlobalPos> seats,
    Optional<GlobalPos> anchor,
    List<UUID> players,
    List<UUID> npcs,
    Map<UUID, GlobalPos> homes,
    Optional<GlobalPos> store,
    HouseIdentity identity,
    Challenges challenges,
    Map<UUID, Integer> ranks) {

  public static final Codec<House> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("lord").forGetter(House::lord),
                      GlobalPos.CODEC
                          .optionalFieldOf("seat")
                          .forGetter(house -> Optional.<GlobalPos>empty()),
                      GlobalPos.CODEC
                          .listOf()
                          .optionalFieldOf("seats", List.of())
                          .forGetter(House::seats),
                      GlobalPos.CODEC.optionalFieldOf("anchor").forGetter(House::anchor),
                      Uuids.CODEC
                          .listOf()
                          .optionalFieldOf("players", List.of())
                          .forGetter(House::players),
                      Uuids.CODEC
                          .listOf()
                          .optionalFieldOf("npcs", List.of())
                          .forGetter(House::npcs),
                      Codec.unboundedMap(Uuids.STRING_CODEC, GlobalPos.CODEC)
                          .optionalFieldOf("homes", Map.of())
                          .forGetter(House::homes),
                      GlobalPos.CODEC.optionalFieldOf("store").forGetter(House::store),
                      HouseIdentity.CODEC
                          .optionalFieldOf("identity", HouseIdentity.NONE)
                          .forGetter(House::identity),
                      Challenges.CODEC
                          .optionalFieldOf("challenges", Challenges.NONE)
                          .forGetter(House::challenges),
                      Codec.unboundedMap(Uuids.STRING_CODEC, Codec.INT)
                          .optionalFieldOf("ranks", Map.of())
                          .forGetter(House::ranks))
                  .apply(
                      instance,
                      (lord,
                          seat,
                          seats,
                          anchor,
                          players,
                          npcs,
                          homes,
                          store,
                          identity,
                          challenges,
                          ranks) ->
                          new House(
                              lord,
                              Stream.concat(seat.stream(), seats.stream()).distinct().toList(),
                              anchor,
                              players,
                              npcs,
                              homes,
                              store,
                              identity,
                              challenges,
                              ranks)));

  public House {
    seats = List.copyOf(seats);
    players = List.copyOf(players);
    npcs = List.copyOf(npcs);
    homes = Map.copyOf(homes);
    ranks = Map.copyOf(ranks);
  }

  public static House founded(final UUID lord, final GlobalPos anchor) {
    return new House(
        lord,
        List.of(),
        Optional.of(anchor),
        List.of(),
        List.of(),
        Map.of(),
        Optional.empty(),
        HouseIdentity.NONE,
        Challenges.NONE,
        Map.of());
  }

  public int household() {
    return size() + 1;
  }

  public int size() {
    return players.size() + npcs.size();
  }

  public boolean hasMember(final UUID member) {
    return players.contains(member) || npcs.contains(member);
  }

  public boolean belongs(final UUID vampire) {
    return lord.equals(vampire) || hasMember(vampire);
  }

  public Stream<UUID> everyone() {
    return Stream.concat(Stream.of(lord), Stream.concat(players.stream(), npcs.stream()));
  }

  public boolean holds(final GlobalPos structure) {
    return seats.contains(structure);
  }

  public Optional<GlobalPos> place(final Optional<GlobalPos> lordsCoffin) {
    return seats.stream().findFirst().or(() -> lordsCoffin).or(() -> anchor);
  }

  public List<GlobalPos> places(final Optional<GlobalPos> lordsCoffin) {
    return seats.isEmpty() ? place(lordsCoffin).stream().toList() : seats;
  }

  public Optional<GlobalPos> homeOf(final UUID npc) {
    return Optional.ofNullable(homes.get(npc)).filter(seats::contains);
  }

  public int rank(final UUID member) {
    return ranks.getOrDefault(member, 0);
  }

  public House withPlayer(final UUID player) {
    return players.contains(player)
        ? this
        : new House(
            lord,
            seats,
            anchor,
            adding(players, player),
            npcs,
            homes,
            store,
            identity,
            challenges,
            ranks);
  }

  public House withNpc(final UUID npc) {
    return npcs.contains(npc)
        ? this
        : new House(
            lord,
            seats,
            anchor,
            players,
            adding(npcs, npc),
            homes,
            store,
            identity,
            challenges,
            ranks);
  }

  public House housedAt(final UUID npc, final GlobalPos structure) {
    if (!npcs.contains(npc) || !seats.contains(structure)) {
      return this;
    }
    final Map<UUID, GlobalPos> moved = new HashMap<>(homes);
    moved.put(npc, structure);
    return new House(lord, seats, anchor, players, npcs, moved, store, identity, challenges, ranks);
  }

  public House without(final UUID member) {
    final Map<UUID, Integer> kept = new HashMap<>(ranks);
    kept.remove(member);
    final Map<UUID, GlobalPos> housed = new HashMap<>(homes);
    housed.remove(member);
    return new House(
        lord,
        seats,
        anchor,
        players.stream().filter(uuid -> !uuid.equals(member)).toList(),
        npcs.stream().filter(uuid -> !uuid.equals(member)).toList(),
        housed,
        store,
        identity,
        challenges.forgetting(member),
        kept);
  }

  public House ranked(final UUID member, final int rank) {
    if (Optional.ofNullable(ranks.get(member)).filter(known -> known == rank).isPresent()) {
      return this;
    }
    final Map<UUID, Integer> known = new HashMap<>(ranks);
    known.put(member, rank);
    return new House(lord, seats, anchor, players, npcs, homes, store, identity, challenges, known);
  }

  public House ledBy(final UUID heir, final boolean formerLordStays) {
    final List<UUID> members = players.stream().filter(uuid -> !uuid.equals(heir)).toList();
    final House passed =
        new House(
            heir,
            seats,
            anchor,
            formerLordStays ? Stream.concat(Stream.of(lord), members.stream()).toList() : members,
            npcs,
            homes,
            store,
            identity,
            challenges.forgetting(heir).settled(),
            ranks);
    return formerLordStays ? passed : passed.without(lord);
  }

  public House withIdentity(final HouseIdentity named) {
    return new House(lord, seats, anchor, players, npcs, homes, store, named, challenges, ranks);
  }

  public House withChallenges(final Challenges next) {
    return new House(lord, seats, anchor, players, npcs, homes, store, identity, next, ranks);
  }

  public House anchoredAt(final GlobalPos at) {
    return new House(
        lord, seats, Optional.of(at), players, npcs, homes, store, identity, challenges, ranks);
  }

  public House withSeat(final GlobalPos structure) {
    return seats.contains(structure)
        ? this
        : new House(
            lord,
            adding(seats, structure),
            anchor,
            players,
            npcs,
            homes,
            store,
            identity,
            challenges,
            ranks);
  }

  public House storeToggled(final GlobalPos at) {
    return new House(
        lord,
        seats,
        anchor,
        players,
        npcs,
        homes,
        store.filter(at::equals).isPresent() ? Optional.empty() : Optional.of(at),
        identity,
        challenges,
        ranks);
  }

  private static <T> List<T> adding(final List<T> list, final T added) {
    final List<T> grown = new ArrayList<>(list);
    grown.add(added);
    return grown;
  }
}
