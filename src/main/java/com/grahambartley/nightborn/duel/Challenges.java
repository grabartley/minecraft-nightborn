package com.grahambartley.nightborn.duel;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.Uuids;

public record Challenges(Optional<Challenge> pending, Map<UUID, Long> barredUntil) {

  public static final Challenges NONE = new Challenges(Optional.empty(), Map.of());

  public static final Codec<Challenges> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Challenge.CODEC.optionalFieldOf("pending").forGetter(Challenges::pending),
                      Codec.unboundedMap(Uuids.STRING_CODEC, Codec.LONG)
                          .optionalFieldOf("barred_until", Map.of())
                          .forGetter(Challenges::barredUntil))
                  .apply(instance, Challenges::new));

  public Challenges {
    barredUntil = Map.copyOf(barredUntil);
  }

  public boolean barred(final UUID member, final long night) {
    return Optional.ofNullable(barredUntil.get(member)).filter(until -> night < until).isPresent();
  }

  public Challenges declared(final Challenge challenge) {
    return new Challenges(Optional.of(challenge), barredUntil);
  }

  public Challenges settled() {
    return new Challenges(Optional.empty(), barredUntil);
  }

  public Challenges lost(final UUID challenger, final long until) {
    final Map<UUID, Long> barred = new HashMap<>(barredUntil);
    barred.put(challenger, until);
    return new Challenges(Optional.empty(), barred);
  }

  public Challenges pruned(final long night) {
    final Map<UUID, Long> barred = new HashMap<>(barredUntil);
    barred.values().removeIf(until -> night >= until);
    return new Challenges(pending, barred);
  }

  public Challenges forgetting(final UUID member) {
    final Map<UUID, Long> barred = new HashMap<>(barredUntil);
    barred.remove(member);
    return new Challenges(
        pending.filter(challenge -> !challenge.challenger().equals(member)), barred);
  }
}
