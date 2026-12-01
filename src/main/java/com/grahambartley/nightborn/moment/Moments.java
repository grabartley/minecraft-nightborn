package com.grahambartley.nightborn.moment;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.config.FactionSettings;
import com.grahambartley.nightborn.network.PlayerCues;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public final class Moments {

  static final Identifier STILL = Identifier.of(Nightborn.MOD_ID, "moment_still");
  static final Identifier GROUNDED = Identifier.of(Nightborn.MOD_ID, "moment_grounded");
  static final int TICKS_PER_SECOND = 20;

  private static final MomentRuns RUNS = new MomentRuns();

  private Moments() {}

  public static void register() {
    MomentAttachment.register();
    MomentScript.register();
    MomentEffects.register();
    ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> end(handler.player));
    ServerLifecycleEvents.SERVER_STOPPING.register(
        server -> server.getPlayerManager().getPlayerList().forEach(Moments::end));
    ServerTickEvents.END_SERVER_TICK.register(Moments::tick);
    ServerLivingEntityEvents.ALLOW_DAMAGE.register(
        (entity, source, amount) ->
            !locked(entity) || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY));
    AttackEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) ->
            locked(player) ? ActionResult.FAIL : ActionResult.PASS);
    AttackBlockCallback.EVENT.register(
        (player, world, hand, pos, direction) ->
            locked(player) ? ActionResult.FAIL : ActionResult.PASS);
    UseBlockCallback.EVENT.register(
        (player, world, hand, hit) -> locked(player) ? ActionResult.FAIL : ActionResult.PASS);
    UseEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) ->
            locked(player) ? ActionResult.FAIL : ActionResult.PASS);
    UseItemCallback.EVENT.register(
        (player, world, hand) ->
            locked(player)
                ? TypedActionResult.fail(player.getStackInHand(hand))
                : TypedActionResult.pass(player.getStackInHand(hand)));
  }

  public static boolean locked(final LivingEntity entity) {
    return MomentAttachment.get(entity) != null || RUNS.officiating(entity);
  }

  public static MomentState begin(final ServerPlayerEntity player, final Moment moment) {
    return start(player, moment, null, () -> {});
  }

  public static MomentState begin(
      final ServerPlayerEntity player, final Moment moment, final Runnable landed) {
    return start(player, moment, null, landed);
  }

  public static <O extends LivingEntity & MomentOfficiant> MomentState begin(
      final ServerPlayerEntity player,
      final Moment moment,
      final O officiant,
      final Runnable landed) {
    return start(player, moment, officiant, landed);
  }

  private static MomentState start(
      final ServerPlayerEntity player,
      final Moment moment,
      @Nullable final LivingEntity officiant,
      final Runnable landed) {
    final FactionSettings settings = ServerConfigService.current().factions();
    final MomentScript script = MomentScript.of(player.getRegistryManager(), moment);
    final int cameraTicks = script.cameraTicks(settings.ceremonySeconds() * TICKS_PER_SECOND);
    final int cardTicks = settings.titleCardSeconds() * TICKS_PER_SECOND;
    player.stopRiding();
    float yaw = player.getYaw();
    RUNS.end(player.getUuid()).ifPresent(Moments::finish);
    final boolean led =
        officiant instanceof MomentOfficiant
            && script.officiant().isPresent()
            && !RUNS.officiating(officiant);
    if (led && officiant instanceof MomentOfficiant leading) {
      final MomentScript.Officiant role = script.officiant().get();
      final MomentStance.Place place = place(player, officiant, role.distance());
      yaw = place.subjectYaw();
      player.networkHandler.requestTeleport(player.getX(), player.getY(), player.getZ(), yaw, 0.0F);
      leading.officiate(player, place, role.settleTicks());
    }
    final MomentState state =
        new MomentState(
            moment,
            player.getServerWorld().getTime(),
            yaw,
            player.getPos(),
            cameraTicks,
            cardTicks,
            led);
    MomentAttachment.set(player, state);
    final MomentRuns.Run run = RUNS.begin(player.getUuid(), led ? officiant : null, landed);
    hold(player, true);
    pin(player, state);
    for (final MomentBeat beat : MomentSchedule.due(script.beats(), 0, cameraTicks)) {
      perform(player, moment, beat, Optional.of(run));
    }
    return state;
  }

  private static MomentStance.Place place(
      final ServerPlayerEntity player, final LivingEntity officiant, final double distance) {
    final List<MomentStance.Place> places =
        MomentStance.around(player.getPos(), officiant.getPos(), player.getYaw(), distance);
    return places.stream()
        .filter(
            place ->
                player
                    .getServerWorld()
                    .isSpaceEmpty(
                        officiant,
                        officiant
                            .getBoundingBox()
                            .offset(place.spot().subtract(officiant.getPos()))))
        .findFirst()
        .orElse(places.getFirst());
  }

  private static void tick(final MinecraftServer server) {
    for (final ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
      final MomentState state = MomentAttachment.get(player);
      if (state != null) {
        tick(player, state);
      }
    }
  }

  private static void tick(final ServerPlayerEntity player, final MomentState before) {
    final MomentScript script = MomentScript.of(player.getRegistryManager(), before.moment());
    final Optional<MomentRuns.Run> run = RUNS.of(player.getUuid());
    final MomentState state =
        run.filter(MomentRuns.Run::lostOfficiant)
            .map(lost -> resume(player, before, script, lost))
            .orElse(before);
    final int elapsed = (int) (player.getServerWorld().getTime() - state.startedAt());
    if (state.phase(elapsed) == MomentState.Phase.OVER) {
      end(player);
      return;
    }
    hold(player, true);
    pin(player, state);
    if (elapsed > 0) {
      for (final MomentBeat beat :
          MomentSchedule.due(script.beats(), elapsed, state.cameraTicks())) {
        perform(player, state.moment(), beat, run);
      }
    }
    if (elapsed >= state.cameraTicks()) {
      run.ifPresent(MomentRuns.Run::land);
    }
  }

  private static MomentState resume(
      final ServerPlayerEntity player,
      final MomentState state,
      final MomentScript script,
      final MomentRuns.Run run) {
    release(run);
    final long now = player.getServerWorld().getTime();
    final int resumeAt = script.officiant().map(MomentScript.Officiant::resumeTick).orElse(0);
    final boolean skips = now - state.startedAt() < resumeAt;
    if (skips) {
      MomentSchedule.before(script.beats(), resumeAt, state.cameraTicks()).stream()
          .flatMap(beat -> beat.sound().stream())
          .filter(MomentBeat.Sound::sustained)
          .forEach(sound -> MomentStage.hush(player, state.moment(), sound));
    }
    final MomentState resumed =
        state.resumedAt(now, skips ? resumeAt : (int) (now - state.startedAt()));
    MomentAttachment.set(player, resumed);
    return resumed;
  }

  private static void perform(
      final ServerPlayerEntity player,
      final Moment moment,
      final MomentBeat beat,
      final Optional<MomentRuns.Run> run) {
    beat.sound().ifPresent(sound -> MomentStage.sound(player, moment, sound));
    beat.burst().ifPresent(burst -> MomentStage.burst(player, moment, burst));
    final Optional<LivingEntity> officiant = run.flatMap(MomentRuns.Run::officiant);
    beat.clip()
        .ifPresent(
            clip -> {
              if (clip.actor() == MomentBeat.Actor.SUBJECT) {
                PlayerCues.power(player, clip.name());
              } else if (officiant.orElse(null) instanceof MomentOfficiant leading) {
                leading.showPower(clip.name());
              }
            });
    beat.equip()
        .ifPresent(
            equip ->
                officiant.ifPresent(
                    holder -> {
                      holder.equipStack(
                          equip.slot(),
                          equip
                              .item()
                              .map(item -> new ItemStack(Registries.ITEM.get(item)))
                              .orElse(ItemStack.EMPTY));
                      run.ifPresent(running -> running.equipped(equip.slot()));
                    }));
  }

  private static void end(final ServerPlayerEntity player) {
    MomentAttachment.set(player, null);
    hold(player, false);
    RUNS.end(player.getUuid()).ifPresent(Moments::finish);
  }

  private static void finish(final MomentRuns.Run run) {
    run.land();
    release(run);
  }

  private static void release(final MomentRuns.Run run) {
    final Optional<LivingEntity> officiant = run.officiant();
    final Set<EquipmentSlot> held = run.releaseOfficiant();
    officiant.ifPresent(
        holder -> {
          held.forEach(slot -> holder.equipStack(slot, ItemStack.EMPTY));
          if (holder instanceof MomentOfficiant leading) {
            leading.dismiss();
          }
        });
  }

  private static void pin(final ServerPlayerEntity player, final MomentState state) {
    if (player.hasVehicle()) {
      player.stopRiding();
    }
    if (player.isFallFlying()) {
      player.stopFallFlying();
    }
    if (player.getAbilities().flying) {
      player.getAbilities().flying = false;
      player.sendAbilitiesUpdate();
    }
    player.setVelocity(Vec3d.ZERO);
    if (state.drifted(player.getPos())) {
      player.requestTeleport(state.at().getX(), state.at().getY(), state.at().getZ());
    }
  }

  private static void hold(final LivingEntity entity, final boolean held) {
    hold(entity, EntityAttributes.GENERIC_MOVEMENT_SPEED, STILL, held);
    hold(entity, EntityAttributes.GENERIC_JUMP_STRENGTH, GROUNDED, held);
  }

  private static void hold(
      final LivingEntity entity,
      final RegistryEntry<EntityAttribute> attribute,
      final Identifier id,
      final boolean held) {
    final EntityAttributeInstance instance = entity.getAttributeInstance(attribute);
    if (instance == null) {
      return;
    }
    if (!held) {
      instance.removeModifier(id);
    } else if (!instance.hasModifier(id)) {
      instance.addTemporaryModifier(
          new EntityAttributeModifier(
              id, -1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
  }
}
