package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.network.PlayerCues;
import com.grahambartley.nightborn.skill.PowerShow;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class LimbMoments {

  private record Pending(LimbLanding landing, Runnable land) {}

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
    if (busy(entity)) {
      return;
    }
    final long wait =
        SilverLimbData.terms(entity.getWorld().getRegistryManager()).landTick(clip.timing(part));
    if (entity instanceof MobEntity mob) {
      mob.getNavigation().stop();
    }
    show(entity, clip.clip(part));
    PENDING.put(
        entity,
        new Pending(new LimbLanding(entity.getPos(), entity.getWorld().getTime() + wait), land));
  }

  public static void show(final LivingEntity entity, final String clip) {
    if (entity instanceof ServerPlayerEntity player) {
      PlayerCues.power(player, clip);
    } else if (entity instanceof PowerShow show) {
      show.showPower(clip);
    }
  }

  private static void tick() {
    for (final Map.Entry<LivingEntity, Pending> entry : List.copyOf(PENDING.entrySet())) {
      final LivingEntity entity = entry.getKey();
      final LimbLanding.Step step =
          entry
              .getValue()
              .landing()
              .step(
                  entity.isAlive() && !entity.isRemoved(),
                  entity.getPos(),
                  entity.hurtTime > 0,
                  entity.getWorld().getTime());
      if (step == LimbLanding.Step.WAIT) {
        continue;
      }
      PENDING.remove(entity);
      if (step != LimbLanding.Step.DROP) {
        entry.getValue().land().run();
      }
      if (step != LimbLanding.Step.LAND) {
        show(entity, "");
      }
    }
  }
}
