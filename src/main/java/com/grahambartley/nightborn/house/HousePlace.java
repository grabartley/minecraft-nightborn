package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.coffin.CoffinOwnersState;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.GlobalPos;

public final class HousePlace {

  private HousePlace() {}

  public static Optional<GlobalPos> of(final MinecraftServer server, final House house) {
    return house.place(lordsCoffin(server, house));
  }

  public static List<GlobalPos> all(final MinecraftServer server, final House house) {
    return house.places(lordsCoffin(server, house));
  }

  public static Optional<GlobalPos> homeOf(
      final MinecraftServer server, final House house, final UUID npc) {
    return house.homeOf(npc).or(() -> follow(server, house));
  }

  public static Optional<GlobalPos> follow(final MinecraftServer server, final House house) {
    final Optional<GlobalPos> place = of(server, house);
    if (house.seats().isEmpty() && place.isPresent() && !place.equals(house.anchor())) {
      Houses.get(server).put(house.anchoredAt(place.get()));
    }
    return place;
  }

  private static Optional<GlobalPos> lordsCoffin(final MinecraftServer server, final House house) {
    return house.seats().isEmpty()
        ? CoffinOwnersState.get(server).coffinOf(house.lord())
        : Optional.empty();
  }
}
