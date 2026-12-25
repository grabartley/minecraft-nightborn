package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gear.HandShot;
import com.grahambartley.nightborn.gun.GunCues;
import com.grahambartley.nightborn.gun.Guns;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunItem;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunSupply;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class GunSidearm {

  private HunterAction reloadPose = HunterAction.NONE;

  static boolean reloads(
      final boolean held, final boolean loaded, final boolean canReload, final boolean pressed) {
    return held && !loaded && canReload && !pressed;
  }

  static boolean drops(final boolean hunting, final boolean pressed) {
    return !hunting || pressed;
  }

  static HunterAction aim(final ItemStack gun, final Arm mainArm) {
    return gun.getItem() instanceof GunItem
        ? HunterAction.byAnimation(GunCues.clip(GunCues.AIM, mainArm != Arm.RIGHT))
        : HunterAction.NONE;
  }

  static boolean reloadStep(final String action) {
    return GunCues.PRIME.equals(action)
        || GunCues.SEAT.equals(action)
        || GunCues.RAM.equals(action);
  }

  static Optional<Identifier> round(
      final HunterKit kit, final boolean musketoon, final boolean silverRaid) {
    return kit.gun(musketoon).map(gun -> gun.roundFor(silverRaid));
  }

  static boolean slung(final boolean musketoon, final boolean loaded) {
    return musketoon && loaded;
  }

  static GunSupply supply(final KitBelt belt, final HunterKit kit, final boolean silverRaid) {
    return new BeltGunSupply(belt, round(kit, belt.carriesMusketoon(), silverRaid));
  }

  public <T extends MobEntity & GuildFighter> ItemStack stack(
      final T hunter, final HunterKit kit, final boolean silverRaid) {
    final KitBelt belt = hunter.belt();
    if (!belt.carriesGun()) {
      return ItemStack.EMPTY;
    }
    if (belt.gun().isEmpty()) {
      final GunSupply supply = supply(belt, kit, silverRaid);
      kit.gun(belt.carriesMusketoon())
          .flatMap(carried -> GuildData.item(carried.item()))
          .map(ItemStack::new)
          .ifPresent(
              gun -> {
                Guns.load(hunter.getWorld(), gun, firstRound(hunter, gun, supply));
                belt.holdGun(gun);
              });
    }
    return belt.gun();
  }

  private static ItemStack firstRound(
      final LivingEntity hunter, final ItemStack gun, final GunSupply supply) {
    return GunInfo.of(hunter.getWorld(), gun)
        .flatMap(info -> supply.take(info::fires))
        .orElse(ItemStack.EMPTY);
  }

  <T extends MobEntity & GuildFighter> ItemStack resting(
      final T hunter, final HunterKit kit, final boolean silverRaid) {
    final ItemStack gun = stack(hunter, kit, silverRaid);
    return slung(hunter.belt().carriesMusketoon(), GunShooting.ready(hunter, Hand.OFF_HAND, gun))
        ? ItemStack.EMPTY
        : gun;
  }

  static boolean ready(final LivingEntity hunter, final ItemStack gun) {
    return GunShooting.ready(hunter, Hand.OFF_HAND, gun) && !GunShooting.reloading(hunter);
  }

  void gunwork(final String clip, final String action) {
    if (reloadStep(action)) {
      reloadPose = HunterAction.byAnimation(clip);
    }
  }

  HunterAction reloadPose() {
    return reloadPose;
  }

  public <T extends MobEntity & GuildFighter> void tick(
      final T hunter, @Nullable final LivingEntity target) {
    final boolean held = hunter.getOffHandStack().getItem() instanceof GunItem;
    final boolean hunting = target != null && target.isAlive();
    final boolean pressed = hunting && ReloadTiming.pressed(hunter, target);
    if (GunShooting.reloading(hunter)) {
      if (!held || drops(hunting, pressed)) {
        GunShooting.stopReloading(hunter);
      }
      return;
    }
    reloadPose = HunterAction.NONE;
    if (hunting
        && reloads(
            held,
            GunShooting.ready(hunter, Hand.OFF_HAND),
            GunShooting.canReload(hunter, Hand.OFF_HAND),
            pressed)) {
      GunShooting.startReload(hunter, Hand.OFF_HAND);
    }
  }

  public static <T extends MobEntity & GuildFighter> boolean fire(
      final T hunter, final LivingEntity target, final float blur) {
    final ItemStack held = hunter.getOffHandStack();
    return ready(hunter, held)
        && hunter.getWorld() instanceof ServerWorld world
        && GunShooting.fire(
                world,
                hunter,
                Hand.OFF_HAND,
                Guns.spread(world, held, HandShot.spread(blur)),
                target)
            != GunShooting.Outcome.NOT_READY;
  }
}
