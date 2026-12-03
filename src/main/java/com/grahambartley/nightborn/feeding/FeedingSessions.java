package com.grahambartley.nightborn.feeding;

import com.grahambartley.nightborn.blood.BloodGifts;
import com.grahambartley.nightborn.blood.BloodQuality;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.network.PlayerCue;
import com.grahambartley.nightborn.network.PlayerCues;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.ward.Wards;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class FeedingSessions {

  static final int RESIST_COOLDOWN_TICKS = 40;
  static final double REACH_SLACK = 1.5;

  private static final Map<UUID, FeedingSession> SESSIONS = new HashMap<>();
  private static final Map<UUID, Long> LAST_FED = new HashMap<>();
  private static final Map<UUID, Long> SHAKEN_OFF_UNTIL = new HashMap<>();

  private FeedingSessions() {}

  public static void register() {
    VictimStruggles.register();
    UseEntityCallback.EVENT.register(Lancet::onUse);
    UseEntityCallback.EVENT.register(FeedingInteraction::onUse);
    AttackEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) ->
            !world.isClient && finishing(player) ? ActionResult.FAIL : ActionResult.PASS);
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, dealt, taken, blocked) -> {
          if (taken > 0.0F
              && source.getAttacker() != null
              && finishing(entity)
              && entity instanceof ServerPlayerEntity vampire) {
            interrupt(vampire);
          }
        });
    ServerTickEvents.END_SERVER_TICK.register(FeedingSessions::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> clearAll());
    ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> end(handler.getPlayer()));
    ServerEntityEvents.ENTITY_UNLOAD.register(
        (entity, world) -> {
          if (!(entity instanceof PlayerEntity)) {
            LAST_FED.remove(entity.getUuid());
          }
        });
  }

  public static void fed(final Entity vampire, final long now) {
    LAST_FED.put(vampire.getUuid(), now);
  }

  public static boolean isFeeding(final Entity vampire) {
    return SESSIONS.containsKey(vampire.getUuid());
  }

  public static boolean finishing(final Entity vampire) {
    final FeedingSession session = SESSIONS.get(vampire.getUuid());
    return session != null && session.finisher();
  }

  public static long ticksSinceFed(final Entity vampire, final long now) {
    final Long last = LAST_FED.get(vampire.getUuid());
    return last == null ? -1 : now - last;
  }

  public static void end(final LivingEntity vampire) {
    final FeedingSession session = SESSIONS.remove(vampire.getUuid());
    if (session != null && vampire instanceof ServerPlayerEntity player) {
      finish(player, session, ServerConfigService.current());
    }
  }

  public static void release(final LivingEntity victim) {
    if (victim.getServer() == null) {
      return;
    }
    BiteGrips.clear(victim);
    SESSIONS.entrySet().stream()
        .filter(entry -> entry.getValue().victim().equals(victim.getUuid()))
        .map(Map.Entry::getKey)
        .toList()
        .forEach(
            vampire -> {
              final ServerPlayerEntity feeder =
                  victim.getServer().getPlayerManager().getPlayer(vampire);
              if (feeder != null) {
                end(feeder);
              } else {
                SESSIONS.remove(vampire);
              }
            });
  }

  public static void struggle(final ServerPlayerEntity victim) {
    final List<VictimStruggles.Hold> holds = new ArrayList<>();
    SESSIONS.forEach(
        (vampire, session) -> {
          final ServerPlayerEntity holder =
              victim.getServer().getPlayerManager().getPlayer(vampire);
          if (holder != null && session.victim().equals(victim.getUuid())) {
            holds.add(new VictimStruggles.Hold(holder, session));
          }
        });
    if (!holds.isEmpty()) {
      VictimStruggles.press(victim, holds, ServerConfigService.current().feeding());
    }
  }

  static void hold(
      final ServerPlayerEntity vampire,
      final LivingEntity victim,
      final BloodQuality quality,
      final boolean finisher) {
    final long now = vampire.getServerWorld().getTime();
    if (now < SHAKEN_OFF_UNTIL.getOrDefault(vampire.getUuid(), Long.MIN_VALUE)) {
      return;
    }
    final FeedingSession current = SESSIONS.get(vampire.getUuid());
    if (current != null && current.victim().equals(victim.getUuid())) {
      current.held(now);
      return;
    }
    if (current != null && current.finisher()) {
      return;
    }
    end(vampire);
    final Optional<Identifier> gift =
        BloodGifts.forPrey(vampire.getServerWorld().getRegistryManager(), victim.getType());
    SESSIONS.put(
        vampire.getUuid(),
        finisher
            ? FeedingSession.finisher(
                victim.getUuid(),
                quality,
                gift,
                now,
                ServerConfigService.current().feeding().finisherDrainTicks())
            : FeedingSession.bite(victim.getUuid(), quality, gift, now));
    if (finisher) {
      PlayerCues.send(vampire, PlayerCue.FINISHER);
    }
  }

  private static void interrupt(final ServerPlayerEntity vampire) {
    final FeedingSession session = SESSIONS.remove(vampire.getUuid());
    if (session != null) {
      finish(vampire, session, ServerConfigService.current());
    }
  }

  private static void tick(final MinecraftServer server) {
    final NightbornConfig config = ServerConfigService.current();
    final Map<LivingEntity, List<VictimStruggles.Hold>> held = new HashMap<>();
    final Set<UUID> brokeFree = new HashSet<>();
    final Iterator<Map.Entry<UUID, FeedingSession>> sessions = SESSIONS.entrySet().iterator();
    while (sessions.hasNext()) {
      final Map.Entry<UUID, FeedingSession> entry = sessions.next();
      final ServerPlayerEntity vampire = server.getPlayerManager().getPlayer(entry.getKey());
      final FeedingSession session = entry.getValue();
      if (vampire == null) {
        sessions.remove();
        continue;
      }
      final ServerWorld world = vampire.getServerWorld();
      final long now = world.getTime();
      final LivingEntity victim = victimOf(server, session);
      if (brokeFree.contains(session.victim())) {
        sessions.remove();
        shakenOff(vampire, victim, session, config, now);
        continue;
      }
      if (victim == null
          || victim.getWorld() != world
          || !victim.isAlive()
          || session.released(now)
          || Wards.wards(victim)
          || BiteQuarry.guards(victim)
          || !inReach(vampire, victim)) {
        sessions.remove();
        finish(vampire, victim, session, config);
        continue;
      }
      if (session.finisherDue(now)) {
        sessions.remove();
        Feeder.finishOff(world, vampire, victim, session, config);
        finish(vampire, victim, session, config);
        continue;
      }
      if (session.finisher()) {
        VictimHold.apply(vampire, session.biterAnchorAt(vampire.getPos()));
      }
      if (session.drinkDue(now)) {
        final Feeder.Result result = Feeder.drink(world, vampire, victim, session, config);
        if (result == Feeder.Result.RESISTED) {
          sessions.remove();
          brokeFree.add(victim.getUuid());
          shakenOff(vampire, victim, session, config, now);
          continue;
        }
        if (result != Feeder.Result.CONTINUE) {
          sessions.remove();
          finish(vampire, victim, session, config);
          continue;
        }
      }
      VictimHold.apply(victim, session.anchorAt(victim.getPos()));
      held.computeIfAbsent(victim, key -> new ArrayList<>())
          .add(new VictimStruggles.Hold(vampire, session));
    }
    if (!brokeFree.isEmpty()) {
      releaseBrokenFree(server, brokeFree, held, config);
    }
    VictimStruggles.tick(server, held, config.feeding());
  }

  private static void releaseBrokenFree(
      final MinecraftServer server,
      final Set<UUID> brokeFree,
      final Map<LivingEntity, List<VictimStruggles.Hold>> held,
      final NightbornConfig config) {
    held.keySet().removeIf(victim -> brokeFree.contains(victim.getUuid()));
    final Iterator<Map.Entry<UUID, FeedingSession>> sessions = SESSIONS.entrySet().iterator();
    while (sessions.hasNext()) {
      final Map.Entry<UUID, FeedingSession> entry = sessions.next();
      final ServerPlayerEntity vampire = server.getPlayerManager().getPlayer(entry.getKey());
      if (vampire != null && brokeFree.contains(entry.getValue().victim())) {
        sessions.remove();
        shakenOff(
            vampire,
            victimOf(server, entry.getValue()),
            entry.getValue(),
            config,
            vampire.getServerWorld().getTime());
      }
    }
  }

  private static void shakenOff(
      final ServerPlayerEntity vampire,
      @Nullable final LivingEntity victim,
      final FeedingSession session,
      final NightbornConfig config,
      final long now) {
    finish(vampire, victim, session, config);
    SHAKEN_OFF_UNTIL.put(vampire.getUuid(), now + RESIST_COOLDOWN_TICKS);
  }

  private static void finish(
      final ServerPlayerEntity vampire,
      final FeedingSession session,
      final NightbornConfig config) {
    finish(vampire, victimOf(vampire.getServer(), session), session, config);
  }

  private static void finish(
      final ServerPlayerEntity vampire,
      @Nullable final LivingEntity victim,
      final FeedingSession session,
      final NightbornConfig config) {
    fed(vampire, vampire.getServerWorld().getTime());
    Feeder.finish(vampire, victim, session, config);
  }

  @Nullable
  private static LivingEntity victimOf(final MinecraftServer server, final FeedingSession session) {
    return Victims.find(server, session.victim()).orElse(null);
  }

  private static boolean inReach(final ServerPlayerEntity vampire, final LivingEntity victim) {
    final double reach = vampire.getEntityInteractionRange() + REACH_SLACK;
    return vampire.squaredDistanceTo(victim) <= reach * reach;
  }

  public static void clearAll() {
    SESSIONS.clear();
    VictimStruggles.clearAll();
    LAST_FED.clear();
    SHAKEN_OFF_UNTIL.clear();
  }
}
