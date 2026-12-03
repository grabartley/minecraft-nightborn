package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.feeding.BiteGrip;
import com.grahambartley.nightborn.feeding.BiteGrips;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public final class HeldGrips {

  private static final Map<Integer, Long> HELD_SINCE = new HashMap<>();
  private static final List<Held> HELD = new ArrayList<>();
  private static int heldByMe = -1;

  private HeldGrips() {}

  public record Held(LivingEntity victim, BiteGrip grip, Entity biter, long sinceHeld) {}

  public static void register() {
    ClientTickEvents.END_WORLD_TICK.register(HeldGrips::tick);
  }

  public static List<Held> held() {
    return List.copyOf(HELD);
  }

  public static Optional<Held> heldByMe() {
    return HELD.stream().filter(held -> held.victim().getId() == heldByMe).findFirst();
  }

  private static void tick(final ClientWorld world) {
    final MinecraftClient client = MinecraftClient.getInstance();
    final long now = world.getTime();
    final List<Held> found = new ArrayList<>();
    heldByMe = -1;
    if (client.player != null) {
      for (final Entity entity : world.getEntities()) {
        if (entity instanceof LivingEntity victim && victim.isAlive()) {
          BiteGrips.heldBy(victim)
              .ifPresent(
                  grip -> found.add(new Held(victim, grip, world.getEntityById(grip.biter()), 0L)));
        }
      }
    }
    final Map<Integer, Long> since =
        HeldSince.next(
            HELD_SINCE,
            found.stream().map(held -> held.victim().getId()).collect(Collectors.toSet()),
            now);
    HELD_SINCE.clear();
    HELD_SINCE.putAll(since);
    HELD.clear();
    for (final Held held : found) {
      HELD.add(
          new Held(
              held.victim(), held.grip(), held.biter(), now - since.get(held.victim().getId())));
      if (held.biter() == client.player) {
        heldByMe = held.victim().getId();
      }
    }
  }
}
