package com.grahambartley.nightborn.mob.household;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.court.CourtHead;
import com.grahambartley.nightborn.mob.home.Housemates;
import com.grahambartley.nightborn.mob.stage.StageCourt;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public final class HouseholdBonds {

  private HouseholdBonds() {}

  public static void alert(final VampireEntity hurt, final LivingEntity attacker, final int range) {
    final boolean attackerIsVampire = Vampires.isVampire(attacker);
    for (final VampireEntity mate : near(hurt, range, attacker)) {
      if (!mate.isSleeping()
          && Housemates.alerted(
              Housemates.share(hurt.homeLife().home(), mate.homeLife().home()),
              attackerIsVampire,
              mate.squaredDistanceTo(hurt),
              range)) {
        mate.setAttacker(attacker);
      }
    }
  }

  public static List<VampireEntity> rally(
      final VampireEntity head, final LivingEntity foe, final int range) {
    final boolean foeIsVampire = Vampires.isVampire(foe);
    final List<VampireEntity> rallied = new ArrayList<>();
    for (final VampireEntity mate : near(head, range, foe)) {
      if (Housemates.rallied(
          Housemates.share(head.homeLife().home(), mate.homeLife().home()),
          foeIsVampire,
          mate.isSleeping(),
          Downed.helpless(mate),
          mate.squaredDistanceTo(head),
          range)) {
        mate.setAttacker(foe);
        mate.setTarget(foe);
        rallied.add(mate);
      }
    }
    return rallied;
  }

  public static void mourn(final ServerWorld world, final VampireEntity dead, final int range) {
    final int factor = CourtHead.own(dead).map(StageCourt::mourningFactor).orElse(1);
    for (final VampireEntity mate : near(dead, range, null)) {
      if (Housemates.alerted(
          Housemates.share(dead.homeLife().home(), mate.homeLife().home()),
          false,
          mate.squaredDistanceTo(dead),
          range)) {
        mate.mourn(world, factor);
      }
    }
  }

  private static List<VampireEntity> near(
      final VampireEntity center, final int range, @Nullable final LivingEntity besides) {
    return center
        .getWorld()
        .getEntitiesByClass(
            VampireEntity.class,
            center.getBoundingBox().expand(range),
            mate -> mate != center && mate != besides && mate.isAlive());
  }
}
