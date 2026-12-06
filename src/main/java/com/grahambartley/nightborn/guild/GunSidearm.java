package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gear.HandShot;
import com.grahambartley.nightborn.gun.Drowning;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunCues;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.gun.GunState;
import com.grahambartley.nightborn.gun.GunSupply;
import com.grahambartley.nightborn.gun.Gunfire;
import com.grahambartley.nightborn.gun.Reloader;
import com.grahambartley.nightborn.gun.Unsteadiness;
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
    return GunItem.profile(gun)
        .map(
            profile ->
                HunterAction.byAnimation(
                    GunCues.clip(profile.clips(), GunCues.AIM, mainArm != Arm.RIGHT)))
        .orElse(HunterAction.NONE);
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

  private static ItemStack charged(
      final ItemStack pistol, final KitBelt belt, final HunterKit kit, final boolean silverRaid) {
    GunItem.profile(pistol)
        .ifPresent(
            gun -> {
              final GunState charged = GunState.EMPTY.filled(gun.shotsPerPowder());
              GunComponents.set(
                  pistol,
                  supply(belt, kit, silverRaid)
                      .takeRound(round -> round.isIn(gun.rounds()))
                      .map(round -> charged.primed().seated(round).rammed())
                      .orElse(charged));
            });
    return pistol;
  }

  static GunSupply supply(final KitBelt belt, final HunterKit kit, final boolean silverRaid) {
    return new BeltGunSupply(belt, round(kit, belt.carriesMusketoon(), silverRaid));
  }

  <T extends MobEntity & GuildFighter> ItemStack stack(
      final T hunter, final HunterKit kit, final boolean silverRaid) {
    final KitBelt belt = hunter.belt();
    if (!belt.carriesGun()) {
      return ItemStack.EMPTY;
    }
    if (belt.gun().isEmpty()) {
      kit.gun(belt.carriesMusketoon())
          .flatMap(carried -> GuildData.item(carried.item()))
          .map(ItemStack::new)
          .ifPresent(gun -> belt.holdGun(charged(gun, belt, kit, silverRaid)));
    }
    return belt.gun();
  }

  <T extends MobEntity & GuildFighter> ItemStack resting(
      final T hunter, final HunterKit kit, final boolean silverRaid) {
    final ItemStack gun = stack(hunter, kit, silverRaid);
    return slung(hunter.belt().carriesMusketoon(), GunItem.loaded(gun)) ? ItemStack.EMPTY : gun;
  }

  static boolean ready(final LivingEntity hunter, final ItemStack gun) {
    return GunItem.loaded(gun) && !GunItem.reloading(hunter);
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
    final ItemStack held = hunter.getOffHandStack();
    if (!(held.getItem() instanceof GunItem)) {
      if (GunItem.reloading(hunter)) {
        hunter.clearActiveItem();
      }
      return;
    }
    Drowning.soak(held, hunter.isSubmergedInWater());
    GunItem.profile(held).ifPresent(gun -> Unsteadiness.watch(hunter, gun));
    final boolean hunting = target != null && target.isAlive();
    final boolean pressed = hunting && ReloadTiming.pressed(hunter, target);
    if (GunItem.reloading(hunter)) {
      if (GunComponents.state(held).loaded() || drops(hunting, pressed)) {
        hunter.clearActiveItem();
      }
      return;
    }
    reloadPose = HunterAction.NONE;
    if (hunting
        && reloads(
            true, GunComponents.state(held).loaded(), Reloader.canStart(hunter, held), pressed)) {
      hunter.setCurrentHand(Hand.OFF_HAND);
    }
  }

  public static <T extends MobEntity & GuildFighter> boolean fire(
      final T hunter, final LivingEntity target, final float blur) {
    final ItemStack held = hunter.getOffHandStack();
    return ready(hunter, held)
        && hunter.getWorld() instanceof ServerWorld world
        && Gunfire.fire(world, hunter, Hand.OFF_HAND, held, HandShot.spread(blur), target)
            != Gunfire.Outcome.NOT_LOADED;
  }
}
