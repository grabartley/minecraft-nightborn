package com.grahambartley.nightborn.ward;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.config.WardSettings;
import com.grahambartley.nightborn.network.PlayerCues;
import com.grahambartley.nightborn.network.PowerClipPayload;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sound.NightbornSounds;
import com.grahambartley.nightborn.vampire.Vampires;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public final class CrucifixRaising {

  public static final Identifier ID = Identifier.of(Nightborn.MOD_ID, "crucifix_raise");

  public static final AttachmentType<CrucifixRaise> TYPE =
      AttachmentRegistry.create(
          ID,
          builder ->
              builder
                  .persistent(CrucifixRaise.CODEC)
                  .syncWith(CrucifixRaise.PACKET_CODEC.cast(), AttachmentSyncPredicate.all()));

  static final int TICKS_PER_SECOND = 20;

  private CrucifixRaising() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(
        world ->
            world
                .getPlayers()
                .forEach(player -> tick(player, ServerConfigService.current().wards())));
    EntityTrackingEvents.START_TRACKING.register(
        (tracked, watcher) -> {
          if (tracked instanceof ServerPlayerEntity holder && raised(holder)) {
            ServerPlayNetworking.send(
                watcher, new PowerClipPayload(holder.getId(), clip(holder, get(holder))));
          }
        });
  }

  public static CrucifixRaise get(final LivingEntity entity) {
    return entity.getAttachedOrElse(TYPE, CrucifixRaise.NONE);
  }

  public static boolean raised(final LivingEntity entity) {
    final CrucifixRaise raise = get(entity);
    return raise.raised(entity.getWorld().getTime()) && holds(entity, hand(raise));
  }

  public static boolean resting(final LivingEntity entity) {
    return get(entity).resting(entity.getWorld().getTime());
  }

  public static boolean raise(
      final LivingEntity entity, final Hand hand, final WardSettings settings) {
    if (Vampires.isVampire(entity) || !holds(entity, hand)) {
      return false;
    }
    return get(entity)
        .raise(
            entity.getWorld().getTime(),
            hand == Hand.OFF_HAND,
            settings.crucifixRaiseSeconds() * TICKS_PER_SECOND,
            settings.crucifixRestSeconds() * TICKS_PER_SECOND)
        .map(
            raise -> {
              if (!entity.getWorld().isClient()) {
                entity.setAttached(TYPE, raise);
                sound(entity, NightbornSounds.CRUCIFIX_RAISE);
                if (entity instanceof ServerPlayerEntity player) {
                  PlayerCues.power(player, clip(player, raise));
                }
              }
              return true;
            })
        .orElse(false);
  }

  public static boolean tick(final LivingEntity entity, final WardSettings settings) {
    final CrucifixRaise raise = get(entity);
    if (raise.equals(CrucifixRaise.NONE)) {
      return false;
    }
    final CrucifixRaise.Step step =
        raise.step(
            entity.getWorld().getTime(),
            holds(entity, hand(raise)),
            settings.crucifixRestSeconds() * TICKS_PER_SECOND);
    if (step.lowered()) {
      lower(entity, step.restTicksLeft());
    }
    if (step.cleared()) {
      entity.removeAttached(TYPE);
    } else if (!step.next().equals(raise)) {
      entity.setAttached(TYPE, step.next());
    }
    return step.lowered();
  }

  private static void lower(final LivingEntity entity, final int restTicks) {
    sound(entity, NightbornSounds.CRUCIFIX_LOWER);
    if (entity instanceof ServerPlayerEntity player) {
      PlayerCues.stopPower(player);
      if (restTicks > 0) {
        Registries.ITEM
            .iterateEntries(WardTags.CRUCIFIXES)
            .forEach(item -> player.getItemCooldownManager().set(item.value(), restTicks));
      }
    }
  }

  private static void sound(final LivingEntity entity, final SoundEvent sound) {
    entity
        .getWorld()
        .playSound(
            null,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            sound,
            entity instanceof ServerPlayerEntity ? SoundCategory.PLAYERS : SoundCategory.HOSTILE,
            1.0F,
            NightbornSounds.variedPitch(entity.getRandom()));
  }

  private static String clip(final ServerPlayerEntity player, final CrucifixRaise raise) {
    return CrucifixRaise.clip(raise.offHand(), player.getMainArm() == Arm.LEFT);
  }

  private static Hand hand(final CrucifixRaise raise) {
    return raise.offHand() ? Hand.OFF_HAND : Hand.MAIN_HAND;
  }

  private static boolean holds(final LivingEntity entity, final Hand hand) {
    return entity.getStackInHand(hand).isIn(WardTags.CRUCIFIXES);
  }
}
