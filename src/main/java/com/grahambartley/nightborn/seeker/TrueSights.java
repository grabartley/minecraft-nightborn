package com.grahambartley.nightborn.seeker;

import com.grahambartley.nightborn.challenge.Deed;
import com.grahambartley.nightborn.challenge.DeedKinds;
import com.grahambartley.nightborn.challenge.Deeds;
import com.grahambartley.nightborn.sight.Sights;
import com.grahambartley.nightborn.skill.PowerReach;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public final class TrueSights {

  private static final Map<UUID, Seeing> ACTIVE = new HashMap<>();

  private TrueSights() {}

  static void register() {
    Sights.standing(TrueSights::show);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> ACTIVE.remove(handler.getPlayer().getUuid()));
    ServerTickEvents.END_SERVER_TICK.register(
        server ->
            ACTIVE.values().removeIf(seeing -> !seeing.lasts(server.getOverworld().getTime())));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE.clear());
  }

  public static void see(final LivingEntity caster, final SightPower power) {
    ACTIVE.put(caster.getUuid(), Seeing.of(caster.getWorld().getTime(), power));
    if (caster instanceof ServerPlayerEntity hunter) {
      hunter.sendMessage(
          Text.translatable("nightborn.seeker.true_sight").formatted(Formatting.GOLD), true);
      return;
    }
    for (final LivingEntity vampire : MarkableVampires.near(caster, power.range())) {
      if (vampire instanceof ServerPlayerEntity player && PowerReach.touches(caster, vampire)) {
        player.sendMessage(
            Text.translatable("nightborn.seeker.seen_you").formatted(Formatting.DARK_RED), true);
      }
    }
  }

  public static boolean bars(final LivingEntity vampire, final Identifier power) {
    final MinecraftServer server = vampire.getServer();
    if (server == null || ACTIVE.isEmpty()) {
      return false;
    }
    final long now = vampire.getWorld().getTime();
    for (final Map.Entry<UUID, Seeing> entry : ACTIVE.entrySet()) {
      final Seeing seeing = entry.getValue();
      final boolean seen =
          SeekerCasters.find(server, entry.getKey())
              .filter(
                  hunter ->
                      hunter.getWorld() == vampire.getWorld()
                          && seeing.bars(power, now, hunter.squaredDistanceTo(vampire))
                          && MarkableVampires.markable(hunter, vampire)
                          && PowerReach.touches(hunter, vampire))
              .isPresent();
      if (seen) {
        return true;
      }
    }
    return false;
  }

  public static boolean seeing(final ServerPlayerEntity hunter) {
    final Seeing seeing = ACTIVE.get(hunter.getUuid());
    return seeing != null && seeing.lasts(hunter.getServerWorld().getTime());
  }

  private static void show(final ServerPlayerEntity hunter, final Map<Integer, Integer> shown) {
    final Seeing seeing = ACTIVE.get(hunter.getUuid());
    if (seeing == null) {
      return;
    }
    if (!seeing.lasts(hunter.getServerWorld().getTime())) {
      ACTIVE.remove(hunter.getUuid());
      return;
    }
    for (final LivingEntity vampire : MarkableVampires.near(hunter, seeing.power().range())) {
      shown.put(vampire.getId(), seeing.power().colour());
      if (seeing.firstSight(vampire.getUuid())) {
        seen(hunter, vampire, seeing.power());
      }
    }
  }

  private static void seen(
      final ServerPlayerEntity hunter, final LivingEntity vampire, final SightPower power) {
    if (vampire instanceof ServerPlayerEntity player) {
      player.sendMessage(
          Text.translatable("nightborn.seeker.seen_you").formatted(Formatting.DARK_RED), true);
    }
    if (Veil.any(power.seesThrough(), vampire)) {
      Deeds.record(
          hunter,
          Deed.of(DeedKinds.SEEN_THROUGH).with(DeedKinds.VAMPIRE, vampire.getUuidAsString()));
    }
  }
}
