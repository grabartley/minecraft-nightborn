package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.ammo.AmmoEntities;
import com.grahambartley.nightborn.ammo.BoltEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class RunMonitorGameTest implements FabricGameTest {

  private static final String ARENA = "nightborn:vampire_arena";
  private static final long HOUR = 3_600_000L;

  @GameTest(templateName = ARENA, batchId = "balance-monitor", tickLimit = 10)
  public void aRunStopsOnceShotsOutliveTheirRoundsPastTheCap(final TestContext context) {
    final List<BoltEntity> bolts = new ArrayList<>();
    for (int i = 0; i < 3; i++) {
      final BoltEntity bolt = context.spawnEntity(AmmoEntities.BOLT, new BlockPos(2 + i, 3, 2));
      bolt.setNoGravity(true);
      bolts.add(bolt);
    }
    final RunMonitor monitor = new RunMonitor(new Watchdog(HOUR, 7_200L, 2), 0L);
    final Progress.Position position = new Progress.Position(1, 1, 0, 10);
    context.assertEquals(
        monitor.tick(context.getWorld(), position, Set::of, Progress.EVERY_MILLIS - 1),
        Optional.empty(),
        "stray shots are not counted before the first progress line is due");
    final Optional<String> stop =
        monitor.tick(context.getWorld(), position, Set::of, Progress.EVERY_MILLIS);
    context.assertTrue(
        stop.filter(reason -> reason.contains("projectiles outlived")).isPresent(),
        "three shots nobody is fighting with pass a cap of two: " + stop);
    bolts.forEach(Entity::discard);
    context.complete();
  }
}
