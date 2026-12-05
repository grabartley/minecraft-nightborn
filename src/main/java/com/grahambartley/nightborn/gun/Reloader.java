package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sound.NightbornSounds;
import java.util.List;
import java.util.Optional;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

public final class Reloader {

  private Reloader() {}

  public static Optional<GunSupply> supply(final LivingEntity holder) {
    if (holder instanceof PlayerEntity player) {
      return Optional.of(new CarriedSupply(player));
    }
    return holder instanceof Gunhand gunhand ? Optional.of(gunhand.gunSupply()) : Optional.empty();
  }

  public static boolean canStart(final LivingEntity holder, final ItemStack gun) {
    final GunState state = GunComponents.state(gun);
    final Optional<GunSupply> supply = supply(holder);
    final Optional<GunProfile> profile = GunItem.profile(gun);
    return supply.isPresent()
        && profile.isPresent()
        && Reload.ready(
            state,
            supply.get().hasGunpowder(),
            supply.get().hasRound(stack -> stack.isIn(profile.get().rounds())));
  }

  public static int stepTicks(final LivingEntity holder, final ItemStack gun) {
    final GunSettings settings = ServerConfigService.current().guns();
    return Reload.stepTicks(
        EnchantmentHelper.getCrossbowChargeTime(
            gun, holder, Reload.seconds(GunItem.profile(gun).orElseThrow().reloadTicks())),
        Gunfire.fouling(gun, settings)
            .reloadStretch(GunComponents.state(gun).fouling(), settings.gunFouledReloadPercent()));
  }

  public static void tick(final LivingEntity holder, final ItemStack gun, final int usedTicks) {
    holder.setSprinting(false);
    final GunState state = GunComponents.state(gun);
    final List<Reload.Step> left = Reload.left(state);
    if (left.isEmpty()) {
      holder.stopUsingItem();
      return;
    }
    if (usedTicks == 0) {
      GunCues.shown(holder, holder.getActiveHand(), Reload.cue(left.getFirst()));
    }
    if (!Reload.stepEnds(usedTicks, stepTicks(holder, gun))) {
      return;
    }
    final Optional<GunSupply> supply = supply(holder);
    if (supply.isEmpty()) {
      holder.stopUsingItem();
      return;
    }
    final Optional<GunState> next =
        step(left.getFirst(), state, supply.get(), GunItem.profile(gun).orElseThrow());
    if (next.isEmpty()) {
      click(holder);
      holder.stopUsingItem();
      return;
    }
    GunComponents.set(gun, next.get());
    sound(holder, left.getFirst(), gun);
    if (next.get().loaded()) {
      holder.stopUsingItem();
    } else {
      GunCues.shown(holder, holder.getActiveHand(), Reload.cue(Reload.left(next.get()).getFirst()));
    }
  }

  public static void click(final LivingEntity holder) {
    holder
        .getWorld()
        .playSound(
            null,
            holder.getX(),
            holder.getY(),
            holder.getZ(),
            NightbornSounds.GUN_CLICK,
            SoundCategory.PLAYERS,
            1.0F,
            1.0F);
  }

  private static Optional<GunState> step(
      final Reload.Step step,
      final GunState state,
      final GunSupply supply,
      final GunProfile profile) {
    return switch (step) {
      case POWDER ->
          supply.takeGunpowder()
              ? Optional.of(state.filled(profile.shotsPerPowder()))
              : Optional.empty();
      case PRIME -> Optional.of(state.primed());
      case SEAT -> supply.takeRound(stack -> stack.isIn(profile.rounds())).map(state::seated);
      case RAM -> Optional.of(state.rammed());
    };
  }

  private static void sound(
      final LivingEntity holder, final Reload.Step step, final ItemStack gun) {
    final GunSettings settings = ServerConfigService.current().guns();
    final boolean fouled =
        Gunfire.fouling(gun, settings).stage(GunComponents.state(gun).fouling())
            != Fouling.Stage.CLEAN;
    final SoundEvent sound = GunItem.profile(gun).orElseThrow().sounds().step(step, fouled);
    holder
        .getWorld()
        .playSound(
            null,
            holder.getX(),
            holder.getY(),
            holder.getZ(),
            sound,
            SoundCategory.PLAYERS,
            1.0F,
            NightbornSounds.variedPitch(holder.getRandom()));
  }
}
