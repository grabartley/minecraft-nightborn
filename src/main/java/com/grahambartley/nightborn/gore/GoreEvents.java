package com.grahambartley.nightborn.gore;

import com.grahambartley.nightborn.blood.BloodQuality;
import com.grahambartley.nightborn.fight.Blow;
import com.grahambartley.nightborn.fight.BlowReading;
import com.grahambartley.nightborn.gun.Guns;
import com.grahambartley.nightborn.network.GorePayload;
import com.grahambartley.nightborn.network.TrackingSends;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.Optional;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

public final class GoreEvents {

  private GoreEvents() {}

  public static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, base, taken, blocked) -> {
          if (!blocked && taken > 0.0F) {
            send(entity, source, onHit(entity, source));
          }
        });
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> send(entity, source, onDeath(entity, source)));
  }

  public static Optional<Gore> onHit(final LivingEntity entity, final DamageSource source) {
    return onHit(entity, BlowReading.read(source, entity));
  }

  public static Optional<Gore> onDeath(final LivingEntity entity, final DamageSource source) {
    return onDeath(entity, BlowReading.read(source, entity));
  }

  private static Optional<Gore> onHit(final LivingEntity entity, final Blow blow) {
    return GoreRules.onHit(bleeds(entity), Vampires.isVampire(entity), blow);
  }

  private static Optional<Gore> onDeath(final LivingEntity entity, final Blow blow) {
    return GoreRules.onDeath(bleeds(entity), Vampires.isVampire(entity), blow);
  }

  private static boolean bleeds(final LivingEntity entity) {
    return Vampires.isVampire(entity) || BloodQuality.of(entity.getType()).isPresent();
  }

  public static float sprayYaw(final LivingEntity entity, final DamageSource source) {
    final Entity from = source.getSource() != null ? source.getSource() : source.getAttacker();
    return from == null
        ? Float.NaN
        : GoreRules.sprayYaw(entity.getX() - from.getX(), entity.getZ() - from.getZ());
  }

  public static void spray(final LivingEntity entity, final Gore gore, final float yaw) {
    spray(entity, gore, yaw, Float.NaN);
  }

  public static float entryShare(final LivingEntity entity, final DamageSource source) {
    return GunShooting.hit(source)
        .map(hit -> GoreRules.entryShare(hit.at().y, entity.getY(), entity.getHeight()))
        .orElse(Float.NaN);
  }

  private static boolean scattered(final LivingEntity entity, final DamageSource source) {
    return GunShooting.hit(source)
        .filter(hit -> Guns.scatters(entity.getWorld(), hit.gun()))
        .isPresent();
  }

  private static void spray(
      final LivingEntity entity, final Gore gore, final float yaw, final float entry) {
    TrackingSends.toSelfAndWatchers(entity, new GorePayload(entity.getId(), gore, yaw, entry));
  }

  private static void send(
      final LivingEntity entity, final DamageSource source, final Optional<Gore> gore) {
    gore.map(kind -> GoreRules.scattered(kind, scattered(entity, source)))
        .ifPresent(
            kind -> spray(entity, kind, sprayYaw(entity, source), entryShare(entity, source)));
  }
}
