package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gear.HandShot;
import com.grahambartley.nightborn.gun.Drowning;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunCues;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.gun.GunState;
import com.grahambartley.nightborn.gun.GunSupply;
import com.grahambartley.nightborn.gun.GunTags;
import com.grahambartley.nightborn.gun.Gunfire;
import com.grahambartley.nightborn.gun.PistolItem;
import com.grahambartley.nightborn.gun.Reloader;
import com.grahambartley.nightborn.gun.Unsteadiness;
import com.grahambartley.nightborn.server.ServerConfigService;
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
      final boolean held, final boolean loaded, final boolean canReload, final boolean foeInReach) {
    return held && !loaded && canReload && !foeInReach;
  }

  static boolean drops(final boolean hunting, final boolean foeInReach) {
    return !hunting || foeInReach;
  }

  static HunterAction aim(final Arm mainArm) {
    return mainArm == Arm.RIGHT ? HunterAction.PISTOL_AIM_LEFT : HunterAction.PISTOL_AIM_RIGHT;
  }

  static HunterAction pose(final String action, final boolean rightArm) {
    return HunterAction.byAnimation(GunCues.clip(action, rightArm));
  }

  static boolean reloadStep(final String action) {
    return GunCues.PRIME.equals(action)
        || GunCues.SEAT.equals(action)
        || GunCues.RAM.equals(action);
  }

  static Optional<Identifier> round(final HunterKit kit, final boolean silverRaid) {
    return kit.pistol().map(pistol -> pistol.roundFor(silverRaid));
  }

  static GunSupply supply(final KitBelt belt, final HunterKit kit, final boolean silverRaid) {
    return new BeltGunSupply(belt, round(kit, silverRaid));
  }

  <T extends MobEntity & GuildFighter> ItemStack stack(
      final T hunter, final HunterKit kit, final boolean silverRaid) {
    final KitBelt belt = hunter.belt();
    if (!belt.carriesPistol()) {
      return ItemStack.EMPTY;
    }
    if (belt.pistol().isEmpty()) {
      final ItemStack pistol = new ItemStack(GunItems.WHEELLOCK_PISTOL);
      final GunState charged =
          GunState.EMPTY.filled(ServerConfigService.current().guns().pistolShotsPerPowder());
      GunComponents.set(
          pistol,
          supply(belt, kit, silverRaid)
              .takeRound(round -> round.isIn(GunTags.PISTOL_ROUNDS))
              .map(round -> charged.primed().seated(round).rammed())
              .orElse(charged));
      belt.holdPistol(pistol);
    }
    return belt.pistol();
  }

  static boolean ready(final LivingEntity hunter) {
    return PistolItem.loaded(hunter.getOffHandStack()) && !PistolItem.reloading(hunter);
  }

  void gunwork(final String action, final boolean rightArm) {
    if (reloadStep(action)) {
      reloadPose = pose(action, rightArm);
    }
  }

  HunterAction reloadPose() {
    return reloadPose;
  }

  public <T extends MobEntity & GuildFighter> void tick(
      final T hunter, @Nullable final LivingEntity target) {
    final ItemStack held = hunter.getOffHandStack();
    if (!(held.getItem() instanceof PistolItem)) {
      if (PistolItem.reloading(hunter)) {
        hunter.clearActiveItem();
      }
      return;
    }
    Drowning.soak(held, hunter.isSubmergedInWater());
    Unsteadiness.watch(hunter, ServerConfigService.current().guns());
    final boolean hunting = target != null && target.isAlive();
    final boolean foeInReach = hunting && hunter.isInAttackRange(target);
    if (PistolItem.reloading(hunter)) {
      if (drops(hunting, foeInReach)) {
        hunter.clearActiveItem();
      }
      return;
    }
    reloadPose = HunterAction.NONE;
    if (hunting
        && reloads(
            true,
            GunComponents.state(held).loaded(),
            Reloader.canStart(hunter, held),
            foeInReach)) {
      hunter.setCurrentHand(Hand.OFF_HAND);
    }
  }

  public static <T extends MobEntity & GuildFighter> boolean fire(
      final T hunter, final LivingEntity target, final float blur) {
    final ItemStack held = hunter.getOffHandStack();
    return ready(hunter)
        && hunter.getWorld() instanceof ServerWorld world
        && Gunfire.fire(world, hunter, Hand.OFF_HAND, held, HandShot.spread(blur), target)
            != Gunfire.Outcome.NOT_LOADED;
  }
}
