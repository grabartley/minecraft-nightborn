package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.balance.Roster.Kind;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.Vec3d;

public class RoundWatchGameTest implements FabricGameTest {

  private static final String ARENA = "nightborn:vampire_arena";
  private static final int TICK_LIMIT = 40;
  private static final double SAME = 1.0E-4;

  @CustomTestProvider
  public Collection<TestFunction> readsHealthOnceTheRankIsBuilt() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final String rank : Tier.RANKS) {
      tests.add(
          new TestFunction(
              "balance-watch",
              "roundwatchgametest.rankhealth." + rank,
              ARENA,
              TICK_LIMIT,
              0L,
              true,
              context -> readsRankHealth(context, Roster.of(Kind.HUNTER, rank))));
    }
    return tests;
  }

  private static void readsRankHealth(final TestContext context, final Roster roster) {
    final MobEntity hunter =
        Fighters.spawn(
            context.getWorld(), roster, context.getAbsolute(new Vec3d(2.5, 2.0, 2.5)), 0.0F);
    hunter.setAiDisabled(true);
    final Map<Side, List<LivingEntity>> fighters = Map.of(Side.HUNTERS, List.of(hunter));
    final RoundWatch watch = new RoundWatch();
    final double base = hunter.getAttributeBaseValue(EntityAttributes.GENERIC_MAX_HEALTH);
    context.assertTrue(
        hunter.getMaxHealth() == base, roster.key() + " spawns with its base health " + base);
    watch.sample(fighters, fighter -> Optional.empty(), 0);
    context.assertTrue(
        watch.stats().get(Side.HUNTERS).fighters() == 0,
        "the hunter is not read before its first tick");
    final boolean[] read = {false};
    context.runAtEveryTick(
        () -> {
          if (read[0] || hunter.age < 1) {
            return;
          }
          read[0] = true;
          watch.sample(fighters, fighter -> Optional.empty(), 1);
          final SideStats stats = watch.stats().get(Side.HUNTERS);
          context.assertTrue(
              hunter.getMaxHealth() > base,
              roster.key() + " has rank health above its base " + base);
          context.assertTrue(stats.fighters() == 1, "the hunter is counted once");
          context.assertTrue(
              Math.abs(stats.averageSpawnHealth() - hunter.getMaxHealth()) < SAME,
              "health at spawn "
                  + stats.averageSpawnHealth()
                  + " against rank health "
                  + hunter.getMaxHealth());
          context.complete();
        });
  }
}
