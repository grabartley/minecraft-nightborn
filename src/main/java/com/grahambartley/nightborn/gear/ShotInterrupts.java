package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.fight.WindUps;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.Gestures;
import com.grahambartley.nightborn.mob.VampirePose;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.slayer.Charges;
import com.grahambartley.nightborn.sound.NightbornSounds;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.Optional;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

public final class ShotInterrupts {

  public record Kind(Item weapon, int staggerTicks, SoundEvent sound) {

    public boolean staggers() {
      return staggerTicks > 0;
    }
  }

  private ShotInterrupts() {}

  static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (victim, source, base, taken, blocked) -> struck(victim, source, blocked));
  }

  public static Optional<Kind> kind(final Entity shot) {
    if (firedBy(shot, GunItems.WHEELLOCK_PISTOL)) {
      return Optional.of(
          new Kind(
              GunItems.WHEELLOCK_PISTOL,
              ServerConfigService.current().guns().pistolStaggerTicks(),
              NightbornSounds.HAND_CROSSBOW_INTERRUPT));
    }
    return HandShots.marked(shot)
        ? Optional.of(
            new Kind(
                GearItems.HAND_CROSSBOW,
                ServerConfigService.current().gear().handCrossbowStaggerTicks(),
                NightbornSounds.HAND_CROSSBOW_INTERRUPT))
        : Optional.empty();
  }

  private static boolean firedBy(final Entity shot, final Item gun) {
    return GunShooting.round(shot).isPresent()
        && shot.getWeaponStack() != null
        && shot.getWeaponStack().isOf(gun);
  }

  public static void landsThroughImmunity(final Entity shot, final Entity target) {
    if (shot != null && kind(shot).isPresent() && target instanceof LivingEntity living) {
      living.timeUntilRegen = 0;
    }
  }

  private static void struck(
      final LivingEntity victim, final DamageSource source, final boolean blocked) {
    final Optional<Kind> kind =
        source.getSource() == null
            ? Optional.empty()
            : kind(source.getSource()).filter(Kind::staggers);
    if (!(source.getAttacker() instanceof LivingEntity shooter)
        || !HandShot.interrupts(
            blocked, kind.isPresent(), Vampires.isVampire(victim), WindUps.windingUp(victim))
        || !Holds.open(shooter, victim, kind.get().staggerTicks())) {
      return;
    }
    Pounces.stop(victim);
    Charges.clear(victim);
    if (victim instanceof MobEntity mob) {
      Holds.stillGoals(mob);
    }
    Gestures.show(victim, VampirePose.SMALL_FLINCH);
    victim
        .getWorld()
        .playSound(
            null, victim.getBlockPos(), kind.get().sound(), SoundCategory.PLAYERS, 1.0F, 1.0F);
    ShotEvents.INTERRUPTED.invoker().interrupted(shooter, victim, kind.get().weapon());
  }
}
