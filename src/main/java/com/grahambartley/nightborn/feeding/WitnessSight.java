package com.grahambartley.nightborn.feeding;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.awareness.api.FallRule;
import com.grahambartley.shared.awareness.api.Gaze;
import com.grahambartley.shared.awareness.api.ViewCone;
import com.grahambartley.shared.awareness.api.WatcherSight;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class WitnessSight {

  public static final TagKey<Block> SEE_THROUGH =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(Nightborn.MOD_ID, "see_through"));

  private static final AwarenessChannel CHANNEL =
      AwarenessChannel.builder(
              Identifier.of(Nightborn.MOD_ID, "witnesses"), new FallRule(0, AwarenessChannel.MAX))
          .seeThrough(SEE_THROUGH)
          .indicators(server -> false)
          .register();

  private WitnessSight() {}

  public static void register() {}

  static <E extends LivingEntity> List<E> watching(
      final ServerWorld world,
      final Class<E> kind,
      final PlayerEntity vampire,
      final int range,
      final Predicate<? super E> watches) {
    if (range <= 0) {
      return List.of();
    }
    return world.getEntitiesByClass(
        kind,
        vampire.getBoundingBox().expand(range),
        watcher -> watches.test(watcher) && sees(watcher, vampire, range));
  }

  static boolean sees(final LivingEntity watcher, final PlayerEntity vampire, final double range) {
    return watcher.isAlive()
        && !watcher.isSleeping()
        && WatcherSight.player(CHANNEL, Gaze.of(watcher), ViewCone.EYES, vampire, range)
            .isPresent();
  }
}
