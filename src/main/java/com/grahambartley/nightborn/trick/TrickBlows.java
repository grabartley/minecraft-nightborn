package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.gear.BleedRule;
import com.grahambartley.nightborn.gear.HunterWeapon;
import com.grahambartley.nightborn.gear.HunterWeapons;
import com.grahambartley.nightborn.gear.VampireBane;
import com.grahambartley.nightborn.gear.WindowBlows;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.vampire.NightbornDamage;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;

public final class TrickBlows {

  public enum Kind {
    BLOW,
    STRIKE,
    SWEEP;

    public boolean counts() {
      return this != SWEEP;
    }

    public boolean follows() {
      return this == BLOW;
    }
  }

  private static final Map<LivingEntity, Landed> LANDED = new WeakHashMap<>();
  private static final Map<LivingEntity, BleedRun> RUNS = new WeakHashMap<>();
  private static final Map<LivingEntity, Kind> FOLLOWING = new WeakHashMap<>();

  private TrickBlows() {}

  static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (victim, source, base, taken, blocked) -> {
          closesOnFeeding(source);
          if (!blocked) {
            landed(victim, source, base);
          }
        });
  }

  static void following(final LivingEntity attacker, final Kind kind, final Runnable blow) {
    FOLLOWING.put(attacker, kind);
    try {
      blow.run();
    } finally {
      FOLLOWING.remove(attacker);
    }
  }

  static Optional<Landed> claim(
      final LivingEntity attacker, final long now, final int strikeTicks) {
    final Landed landed = LANDED.get(attacker);
    if (landed == null || !ChangeRules.strikeOpen(landed.at(), landed.spent(), now, strikeTicks)) {
      return Optional.empty();
    }
    LANDED.put(attacker, landed.spend());
    return Optional.of(landed);
  }

  private static void closesOnFeeding(final DamageSource source) {
    if (source.isOf(NightbornDamage.BITE)
        && source.getAttacker() instanceof LivingEntity biter
        && Vampires.isVampire(biter)) {
      Wounds.closeGash(biter);
    }
  }

  private static void landed(
      final LivingEntity victim, final DamageSource source, final float base) {
    final ItemStack weapon = source.getWeaponStack();
    if (!(source.getAttacker() instanceof LivingEntity attacker)
        || attacker == victim
        || weapon == null
        || !(weapon.getItem() instanceof TrickWeaponItem)
        || !VampireBane.meleeBlow(source)) {
      return;
    }
    final Kind kind = FOLLOWING.getOrDefault(attacker, Kind.BLOW);
    if (!kind.counts()) {
      return;
    }
    final HunterWeapon held = HunterWeapons.of(attacker.getRegistryManager(), weapon);
    final long now = attacker.getWorld().getTime();
    held.trick()
        .ifPresent(
            forms ->
                forms
                    .sounds()
                    .hitSound()
                    .ifPresent(
                        sound ->
                            attacker
                                .getWorld()
                                .playSound(
                                    null,
                                    victim.getX(),
                                    victim.getY(),
                                    victim.getZ(),
                                    sound,
                                    attacker.getSoundCategory(),
                                    1.0F,
                                    0.9F + attacker.getRandom().nextFloat() * 0.2F)));
    if (kind.follows()) {
      LANDED.put(attacker, new Landed(now, victim.getUuid(), false));
      held.trick()
          .map(forms -> forms.of(TrickComponents.form(weapon)))
          .filter(FormStats::sweep)
          .ifPresent(form -> TrickSweep.sweep(attacker, victim, source, base));
    }
    held.bleed().ifPresent(rule -> bleed(attacker, victim, source, rule, now));
  }

  private static void bleed(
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
