package com.grahambartley.nightborn.client.gore;

import com.grahambartley.nightborn.client.state.GoreLevel;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.util.math.MathHelper;

public record DrainSpurt(int drops, SplatterLook look) {

  static final int STRONGEST_BEAT_TICKS = 8;
  static final int WEAKEST_BEAT_TICKS = 18;
  static final int BEAT_DROPS = 12;
  static final int DRIBBLE_TICKS = 3;
  static final int DRIBBLE_DROPS = 1;

  public static DrainSpurt of(
      final GoreLevel gore,
      final ParticlesMode particles,
      final long sinceHeld,
      final float healthShare) {
    final SplatterLook look = SplatterLook.of(gore);
    if (!look.drawn() || particles == ParticlesMode.MINIMAL || sinceHeld < 0) {
      return new DrainSpurt(0, look);
    }
    final int share = (gore == GoreLevel.FULL ? 2 : 1) * (particles == ParticlesMode.ALL ? 2 : 1);
    if (sinceHeld % beatTicks(healthShare) == 0) {
      return new DrainSpurt(Math.max(1, BEAT_DROPS * share / 4), look);
    }
    final boolean dribbles = gore == GoreLevel.FULL && sinceHeld % DRIBBLE_TICKS == 0;
    return new DrainSpurt(dribbles ? DRIBBLE_DROPS : 0, look);
  }

  public static int beatTicks(final float healthShare) {
    final float weakness = 1.0F - MathHelper.clamp(healthShare, 0.0F, 1.0F);
    return Math.round(
        STRONGEST_BEAT_TICKS + (WEAKEST_BEAT_TICKS - STRONGEST_BEAT_TICKS) * weakness);
  }

  public static float sprayYaw(final float awayYaw, final boolean left, final float swing) {
    return awayYaw + (left ? -1.0F : 1.0F) * swing;
  }
}
