package com.grahambartley.nightborn.guild.raiding;

import com.grahambartley.nightborn.Nightborn;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;

public final class FormerLeaders {

  static final String TYPE_KEY = "id";
  static final String FORMER_TYPE = Identifier.of(Nightborn.MOD_ID, "veteran_hunter").toString();
  static final String FORMER_KEY = "Veteran";
  static final String HUNTER_TYPE = Identifier.of(Nightborn.MOD_ID, "hunter").toString();

  private FormerLeaders() {}

  public static void rename(final NbtCompound saved) {
    if (FORMER_TYPE.equals(saved.getString(TYPE_KEY))) {
      saved.putString(TYPE_KEY, HUNTER_TYPE);
    }
  }

  public static boolean former(final NbtCompound saved) {
    return saved.contains(FORMER_KEY);
  }

  public static void keep(final NbtCompound saved, final boolean former) {
    if (former) {
      saved.putBoolean(FORMER_KEY, true);
    }
  }

  public static Optional<RaidLeader> leader(final DynamicRegistryManager registries) {
    return registries
        .getOptional(RaidingData.ARMS)
        .map(registry -> registry.stream())
        .flatMap(FormerLeaders::first);
  }

  static Optional<RaidLeader> first(final Stream<RaidArms> arms) {
    return arms.filter(raid -> raid.leader().isPresent())
        .min(Comparator.comparing(raid -> raid.stage().toString()))
        .flatMap(RaidArms::leader);
  }
}
