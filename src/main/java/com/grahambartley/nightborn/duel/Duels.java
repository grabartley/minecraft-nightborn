package com.grahambartley.nightborn.duel;

import com.grahambartley.nightborn.config.DownedSettings;
import com.grahambartley.nightborn.config.HouseSettings;
import com.grahambartley.nightborn.core.NightTime;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedRules;
import com.grahambartley.nightborn.feeding.FeedingSessions;
import com.grahambartley.nightborn.network.BossArenaPayload;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.VampireAttributes;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public final class Duels {

  static final int REVIEW_TICKS = 20;
  static final int SEEN_FROM = 24;
  static final String BEGINS = "nightborn.duel.begins";

  private static final Map<UUID, Fight> FIGHTS = new HashMap<>();

  private record Fight(Duel duel, DuelStake stake, int shown, DuelSeal seal, Set<UUID> told) {}

  private Duels() {}

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(Duels::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> FIGHTS.clear());
    DuelGuard.register();
  }

  public static void onReview(final Consumer<MinecraftServer> review) {
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % REVIEW_TICKS == 0) {
            review.accept(server);
          }
        });
  }

  public static Optional<Duel> of(final UUID fighter) {
    return FIGHTS.values().stream()
        .map(Fight::duel)
        .filter(duel -> duel.involves(fighter))
        .findFirst();
  }

  public static Optional<ChallengeRules.Review> answer(
      final MinecraftServer server,
      final UUID defender,
      final Challenge challenge,
      final DuelStake stake) {
    if (of(defender).isPresent() || of(challenge.challenger()).isPresent()) {
      return Optional.empty();
    }
    final HouseSettings settings = ServerConfigService.current().houses();
    final ServerPlayerEntity held = server.getPlayerManager().getPlayer(defender);
    final ServerPlayerEntity challenger =
        server.getPlayerManager().getPlayer(challenge.challenger());
    final Optional<Double> apart =
        ready(held) && ready(challenger) && held.getWorld() == challenger.getWorld()
            ? Optional.of((double) held.distanceTo(challenger))
            : Optional.empty();
    final ChallengeRules.Review review =
        ChallengeRules.review(
            challenge,
            night(server),
            ready(challenger),
            settings.answerNights(),
            apart,
            settings.duelReach());
    if (review.outcome() == ChallengeRules.Outcome.MEET) {
      begin(held, challenger, stake, settings);
    }
    return Optional.of(review);
  }

  public static boolean ready(final ServerPlayerEntity player) {
    return player != null
        && player.isAlive()
        && !player.isSpectator()
        && Vampires.isVampire(player)
        && !Downed.helpless(player);
  }

  static void tick(final MinecraftServer server) {
    for (final Fight fight : Map.copyOf(FIGHTS).values()) {
      hold(server, fight);
    }
  }

  private static void begin(
      final ServerPlayerEntity defender,
      final ServerPlayerEntity challenger,
      final DuelStake stake,
      final HouseSettings settings) {
    final Duel duel =
        new Duel(
            defender.getUuid(),
            challenger.getUuid(),
            defender.getWorld().getRegistryKey(),
            DuelRules.circle(defender.getPos(), challenger.getPos(), settings.duelRadius()));
    final Fight fight = new Fight(duel, stake, defender.getId(), new DuelSeal(), new HashSet<>());
    FIGHTS.put(defender.getUuid(), fight);
    show(defender.getServerWorld(), fight);
    for (final ServerPlayerEntity fighter : new ServerPlayerEntity[] {defender, challenger}) {
      FeedingSessions.end(fighter);
      fighter.sendMessage(Text.translatable(BEGINS), false);
    }
    defender
        .getServerWorld()
        .playSound(
            null,
            duel.arena().centre(),
            SoundEvents.BLOCK_BELL_RESONATE,
            SoundCategory.PLAYERS,
            1.5F,
            0.5F);
  }

  private static void hold(final MinecraftServer server, final Fight fight) {
    final Duel duel = fight.duel();
    final ServerWorld world = server.getWorld(duel.world());
    if (world == null || !fight.stake().open(server)) {
      finish(server, fight);
      return;
    }
    final ServerPlayerEntity defender = server.getPlayerManager().getPlayer(duel.defender());
    final ServerPlayerEntity challenger = server.getPlayerManager().getPlayer(duel.challenger());
    final boolean defenderStanding = standing(defender, world);
    final Optional<Boolean> defenderAbsent =
        ChallengeRules.defenderLosesByAbsence(defenderStanding, standing(challenger, world));
    if (defenderAbsent.isPresent() || !defenderStanding) {
      defenderAbsent.ifPresent(
          defenderLeft ->
              fight
                  .stake()
                  .settle(server, duel, defenderLeft ? duel.defender() : duel.challenger()));
      finish(server, fight);
      return;
    }
    fight.seal().hold(world, duel);
    if (server.getTicks() % REVIEW_TICKS == 0) {
      show(world, fight);
    }
  }

  private static boolean standing(final ServerPlayerEntity fighter, final ServerWorld world) {
    return fighter != null
        && fighter.isAlive()
        && fighter.getServerWorld() == world
        && Vampires.isVampire(fighter);
  }

  private static void show(final ServerWorld world, final Fight fight) {
    final BossArenaPayload shown =
        new BossArenaPayload(
            fight.shown(),
            Optional.of(fight.duel().arena()),
            true,
            Optional.empty(),
            Optional.empty());
    final double reach = fight.duel().arena().radius() + SEEN_FROM;
    for (final ServerPlayerEntity viewer :
        world.getPlayers(
            player ->
                player.squaredDistanceTo(
                        fight.duel().arena().midX(), player.getY(), fight.duel().arena().midZ())
                    <= reach * reach)) {
      if (fight.told().add(viewer.getUuid())) {
        ServerPlayNetworking.send(viewer, shown);
      }
    }
  }

  static boolean downed(final LivingEntity loser) {
    final Optional<Fight> fight =
        FIGHTS.values().stream().filter(held -> held.duel().involves(loser.getUuid())).findFirst();
    if (fight.isEmpty() || !(loser.getWorld() instanceof ServerWorld world)) {
      return false;
    }
    final MinecraftServer server = world.getServer();
    final DownedSettings downed = ServerConfigService.current().downed();
    Downed.clear(loser);
    loser.setHealth(
        DownedRules.recoveredHealth(
            loser.getMaxHealth(),
            downed,
            VampireAttributes.value(loser, VampireAttributes.RISE_HEALTH)));
    world.playSound(
        null,
        loser.getBlockPos(),
        SoundEvents.ENTITY_PLAYER_BIG_FALL,
        loser.getSoundCategory(),
        1.0F,
        0.7F);
    fight.get().stake().settle(server, fight.get().duel(), loser.getUuid());
    finish(server, fight.get());
    return true;
  }

  private static void finish(final MinecraftServer server, final Fight fight) {
    FIGHTS.remove(fight.duel().defender());
    for (final UUID viewer : fight.told()) {
      final ServerPlayerEntity player = server.getPlayerManager().getPlayer(viewer);
      if (player != null) {
        ServerPlayNetworking.send(player, BossArenaPayload.left(fight.shown()));
      }
    }
  }

  public static void tell(final MinecraftServer server, final UUID player, final Text message) {
    final ServerPlayerEntity online = server.getPlayerManager().getPlayer(player);
    if (online != null) {
      online.sendMessage(message, false);
      online.playSoundToPlayer(SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.PLAYERS, 1.0F, 0.6F);
    }
  }

  public static long night(final MinecraftServer server) {
    return NightTime.night(server.getOverworld().getTimeOfDay());
  }
}
