package com.grahambartley.nightborn.coffin.duel;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.duel.Challenges;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Uuids;
import net.minecraft.world.PersistentState;

public final class CoffinChallenges extends PersistentState {

  static final String ID = Nightborn.MOD_ID + "_coffin_challenges";
  static final String KEY = "by_owner";
  static final Codec<Map<UUID, Challenges>> CODEC =
      Codec.unboundedMap(Uuids.STRING_CODEC, Challenges.CODEC);

  private final Map<UUID, Challenges> byOwner = new HashMap<>();

  public static CoffinChallenges get(final MinecraftServer server) {
    return server
        .getOverworld()
        .getPersistentStateManager()
        .getOrCreate(
            new PersistentState.Type<>(CoffinChallenges::new, CoffinChallenges::fromNbt, null), ID);
  }

  public Challenges of(final UUID owner) {
    return byOwner.getOrDefault(owner, Challenges.NONE);
  }

  public void put(final UUID owner, final Challenges challenges) {
    final Challenges before =
        challenges.equals(Challenges.NONE) ? byOwner.remove(owner) : byOwner.put(owner, challenges);
    if (!challenges.equals(before == null ? Challenges.NONE : before)) {
      markDirty();
    }
  }

  public void forget(final UUID player) {
    put(player, Challenges.NONE);
    for (final Map.Entry<UUID, Challenges> entry : Map.copyOf(byOwner).entrySet()) {
      put(entry.getKey(), entry.getValue().forgetting(player));
    }
  }

  public Map<UUID, Challenges> all() {
    return Map.copyOf(byOwner);
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    CODEC.encodeStart(NbtOps.INSTANCE, byOwner).ifSuccess(encoded -> nbt.put(KEY, encoded));
    return nbt;
  }

  public static CoffinChallenges fromNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final CoffinChallenges state = new CoffinChallenges();
    if (nbt.contains(KEY)) {
      CODEC
          .parse(NbtOps.INSTANCE, nbt.get(KEY))
          .resultOrPartial(error -> Nightborn.LOGGER.warn("Damaged coffin challenges: {}", error))
          .ifPresent(state.byOwner::putAll);
    }
    return state;
  }
}
