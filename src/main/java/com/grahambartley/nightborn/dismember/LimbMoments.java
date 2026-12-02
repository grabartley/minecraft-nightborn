package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.skill.ClipShow;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;

public final class LimbMoments {

  private record Pending(
      StillHold hold, LimbLanding landing, Optional<LivingEntity> fitter, Runnable land) {}

  private static final Map<LivingEntity, Pending> PENDING = new IdentityHashMap<>();

  private LimbMoments() {}

  static void register() {
    ServerTickEvents.END_SERVER_TICK.register(server -> tick());
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> PENDING.clear());
  }

  public static boolean busy(final LivingEntity entity) {
    return PENDING.containsKey(entity);
  }

  public static void begin(
      final LivingEntity entity, final LimbClip clip, final BodyPart part, final Runnable land) {
    begin(entity, Optional.empty(), clip, part, land);
  }

  public static void beginFitted(
      final LivingEntity entity,
      final LivingEntity fitter,
      final BodyPart part,
      final Runnable land) {
    if (PENDING.values().stream().noneMatch(pending -> pending.fitter().orElse(null) == fitter)) {
      begin(entity, Optional.of(fitter), LimbClip.fitting(true), part, land);
    }
  }

  private static void begin(
      final LivingEntity entity,
      final Optional<LivingEntity> fitter,
      final LimbClip clip,
      final BodyPart part,
      final Runnable land) {
    if (busy(entity)) {
      return;
    }
    final long wait =
        SilverLimbData.terms(entity.getWorld().getRegistryManager()).landTick(clip.timing(part));
    halt(entity);
    ClipShow.show(entity, clip.clip(part));
    fitter.ifPresent(
        other -> {
          halt(other);
          ClipShow.show(other, LimbClip.FIT_OTHER.clip(part));
        });
    PENDING.put(
        entity,
        new Pending(
            new StillHold(entity.getPos(), entity.hurtTime),
            new LimbLanding(entity.getWorld().getTime() + wait),
            fitter,
            land));
  }

  private static void halt(final LivingEntity entity) {
    if (entity instanceof MobEntity mob) {
      mob.getNavigation().stop();
    }
  }

  private static void tick() {
    for (final Map.Entry<LivingEntity, Pending> entry : List.copyOf(PENDING.entrySet())) {
      final LivingEntity entity = entry.getKey();
      final Pending pending = entry.getValue();
      final LimbLanding.Step step =
          pending
              .landing()
              .step(
                  entity.isAlive() && !entity.isRemoved(),
                  pending.hold().breaksOn(entity.getPos(), entity.hurtTime),
                  entity.getWorld().getTime());
      if (step == LimbLanding.Step.WAIT) {
        continue;
      }
      PENDING.remove(entity);
      if (step != LimbLanding.Step.DROP) {
        pending.land().run();
      }
      if (step != LimbLanding.Step.LAND) {
        ClipShow.stop(entity);
        pending.fitter().ifPresent(ClipShow::stop);
      }
    }
  }
}
