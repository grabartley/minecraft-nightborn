package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.gear.BleedRule;
import com.grahambartley.nightborn.gear.VampireBane;
import com.grahambartley.nightborn.gear.WindowBlows;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

final class TrickBleeds {

  private static final Map<LivingEntity, BleedRun> RUNS = new WeakHashMap<>();

  private TrickBleeds() {}

  static void blow(
      final LivingEntity attacker,
      final LivingEntity victim,
      final DamageSource source,
      final BleedRule rule,
      final long now) {
    if (!Vampires.isVampire(victim)) {
      return;
    }
    final BleedRun before = RUNS.get(attacker);
    final BleedRun run =
        before == null
            ? BleedRun.first(victim.getUuid(), now)
            : before.next(victim.getUuid(), now, rule.blowWindowTicks());
    if (run.opens(
        WindowBlows.window(true, VampireBane.meleeBlow(source), Holds.still(victim)),
        rule.afterBlows())) {
      Wounds.gash(victim, rule.bleedTicks());
      RUNS.remove(attacker);
      return;
    }
    RUNS.put(attacker, run);
  }
}
