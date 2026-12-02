package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.config.DismembermentSettings;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.ClipShow;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public final class Regrowth {

  static final SoundEvent WHOLE_SOUND = SoundEvents.BLOCK_BONE_BLOCK_BREAK;
  static final float WHOLE_PITCH = 0.6F;

  private Regrowth() {}

  public static void tick(
      final LivingEntity vampire, final boolean mends, final double healingSpeed) {
    if (!vampire.hasAttached(Dismemberment.TYPE) || !RegrowRules.pulses(vampire.age)) {
      return;
    }
    final BodyState before = Dismemberment.state(vampire);
    apply(
        vampire,
        before,
        RegrowRules.tick(
            before,
            vampire.getWorld().getTime(),
            RegrowRules.fullTicks(settings().vampireRegrowMinutes()),
            RegrowRules.advance(mends, healingSpeed)));
  }

  public static void drained(final LivingEntity vampire) {
    if (vampire.hasAttached(Dismemberment.TYPE)) {
      final BodyState before = Dismemberment.state(vampire);
      apply(vampire, before, RegrowRules.shorten(before, settings().drainRegrowPercent() / 100.0));
    }
  }

  public static void rested(final LivingEntity vampire) {
    if (vampire.hasAttached(Dismemberment.TYPE)) {
      final BodyState before = Dismemberment.state(vampire);
      apply(vampire, before, RegrowRules.regrowAll(before));
    }
  }

  private static void apply(
      final LivingEntity vampire, final BodyState before, final RegrowRules.Outcome outcome) {
    if (!outcome.changed(before)) {
      return;
    }
    Dismemberment.keep(vampire, outcome.body());
    if (!outcome.regrown().isEmpty()) {
      vampire
          .getWorld()
          .playSound(
              null,
              vampire.getBlockPos(),
              WHOLE_SOUND,
              vampire.getSoundCategory(),
              1.0F,
              WHOLE_PITCH);
      RegrownClip.of(outcome.regrown(), vampire.isSleeping())
          .ifPresent(clip -> ClipShow.show(vampire, clip));
    }
  }

  private static DismembermentSettings settings() {
    return ServerConfigService.current().dismemberment();
  }
}
