package com.grahambartley.nightborn.feeding;

import com.grahambartley.nightborn.clothing.Noticing;
import com.grahambartley.nightborn.guild.GuildMasterEntity;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public final class FeedingWitnesses {

  private FeedingWitnesses() {}

  public static boolean anySees(
      final ServerWorld world,
      final PlayerEntity vampire,
      @Nullable final LivingEntity victim,
      final int witnessRange) {
    return !WitnessSight.watching(
            world,
            LivingEntity.class,
            vampire,
            Noticing.feeding(vampire, witnessRange),
            other ->
                other != vampire
                    && other != victim
                    && watches(
                        other instanceof HunterEntity || other instanceof GuildMasterEntity,
                        other instanceof PlayerEntity player && !player.isSpectator(),
                        Vampires.isVampire(other)))
        .isEmpty();
  }

  static boolean watches(final boolean hunterMob, final boolean player, final boolean vampire) {
    return hunterMob || player && !vampire;
  }
}
