package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.feeding.BiteGrip;
import com.grahambartley.nightborn.feeding.BiteGrips;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
    final Map<Integer, Long> stillHeld = new HashMap<>();
    HELD.clear();
    heldByMe = -1;
    if (client.player == null) {
      HELD_SINCE.clear();
      return;
    }
    for (final Entity entity : world.getEntities()) {
      if (!(entity instanceof LivingEntity victim) || !victim.isAlive()) {
        continue;
      }
      final Optional<BiteGrip> grip = BiteGrips.of(victim);
      final Entity biter = grip.map(held -> world.getEntityById(held.biter())).orElse(null);
      if (biter == null) {
        continue;
      }
      final long since = HELD_SINCE.getOrDefault(victim.getId(), now);
      stillHeld.put(victim.getId(), since);
      HELD.add(new Held(victim, grip.get(), biter, now - since));
      if (biter == client.player) {
        heldByMe = victim.getId();
      }
    }
    HELD_SINCE.clear();
    HELD_SINCE.putAll(stillHeld);
  }
}
