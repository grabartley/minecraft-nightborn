package com.grahambartley.nightborn.feeding;

import com.grahambartley.nightborn.clothing.Noticing;
import com.grahambartley.nightborn.village.SuspicionCause;
import com.grahambartley.nightborn.village.WitnessReports;
import java.util.List;
import net.minecraft.entity.EntityInteraction;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public final class VillagerWitnesses {

  static final int PANIC_TICKS = 200;

  private VillagerWitnesses() {}

  public static boolean alert(
      final ServerWorld world,
      final PlayerEntity vampire,
      final LivingEntity victim,
      final FeedingSession session,
      final int witnessRange,
      final DamageSource bite) {
    final List<VillagerEntity> witnesses = witnesses(world, vampire, victim, witnessRange);
    for (final VillagerEntity witness : witnesses) {
      if (session.firstSighting(witness.getUuid())) {
        witness.onInteractionWith(EntityInteraction.VILLAGER_HURT, vampire);
        panic(witness, vampire, bite);
        WitnessReports.saw(world, witness, vampire, SuspicionCause.SEEN_FEEDING);
      }
    }
    return !witnesses.isEmpty();
  }

  public static List<VillagerEntity> witnesses(
      final ServerWorld world,
      final PlayerEntity vampire,
      @Nullable final LivingEntity victim,
      final int witnessRange) {
    return WitnessSight.watching(
        world,
        VillagerEntity.class,
        vampire,
        victim,
        Noticing.feeding(vampire, witnessRange),
        villager -> true);
  }

  public static void panic(
      final VillagerEntity witness, final LivingEntity vampire, final DamageSource cause) {
    witness.getBrain().remember(MemoryModuleType.HURT_BY, cause, PANIC_TICKS);
    witness.getBrain().remember(MemoryModuleType.HURT_BY_ENTITY, vampire, PANIC_TICKS);
  }
}
