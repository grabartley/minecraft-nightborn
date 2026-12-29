package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.config.TrickSettings;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.ClipShow;
import com.grahambartley.nightborn.sound.NightbornSounds;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Arm;

public final class FormChanges {

  record Change(ItemStack stack, long startedAt, TrickForm to, Optional<Landed> claimed) {}

  private static final Map<LivingEntity, Change> CHANGING = new WeakHashMap<>();
  private static final Map<LivingEntity, Long> PRESSED = new WeakHashMap<>();
  private static final Map<LivingEntity, Long> PACED = new WeakHashMap<>();

  private FormChanges() {}

  static void register() {
    ServerTickEvents.END_WORLD_TICK.register(FormChanges::tick);
  }

  public static void press(final LivingEntity holder) {
    final ItemStack held = holder.getMainHandStack();
    switch (ChangeRules.press(
        held.getItem() instanceof TrickWeaponItem
            && TrickStamp.forms(holder.getRegistryManager(), held).isPresent(),
        refused(holder),
        busy(holder),
        holder.handSwinging)) {
      case START -> start(holder, holder.getWorld().getTime());
      case REMEMBER -> PRESSED.put(holder, holder.getWorld().getTime());
      case REFUSE -> refuse(holder);
    }
  }

  public static boolean busy(final LivingEntity holder) {
    return CHANGING.containsKey(holder)
        || PRESSED.containsKey(holder)
        || TrickCasts.casting(holder);
  }

  private static boolean opens(final LivingEntity holder, final ItemStack held) {
    return ChangeRules.opens(
        TrickComponents.form(held) == TrickForm.LONG, TrickCasts.opensLong(holder));
  }

  public static OptionalLong takeChange(final LivingEntity holder) {
    final Long finishedAt = PACED.remove(holder);
    return finishedAt == null ? OptionalLong.empty() : OptionalLong.of(finishedAt);
  }

  static boolean refused(final LivingEntity holder) {
    return ChangeRules.refused(
        Holds.still(holder),
        Downed.helpless(holder),
        GunShooting.reloading(holder) || HandCrossbowItem.reloading(holder));
  }

  private static TrickSettings settings() {
    return ServerConfigService.current().tricks();
  }

  private static void refuse(final LivingEntity holder) {
    play(holder, NightbornSounds.TRICK_REFUSED);
  }

  private static void start(final LivingEntity holder, final long now) {
    final ItemStack stack = holder.getMainHandStack();
    final Optional<TrickForms> forms = TrickStamp.forms(holder.getRegistryManager(), stack);
    if (forms.isEmpty() || !opens(holder, stack)) {
      refuse(holder);
      return;
    }
    final TrickForm to = TrickComponents.form(stack).other();
    final Optional<Landed> claimed =
        ChangeRules.claimsStrike(forms.get().of(to).changeStrike().damage())
            ? TrickBlows.claim(holder, now, settings().trickStrikeTicks())
            : Optional.empty();
    CHANGING.put(holder, new Change(stack, now, to, claimed));
    stack.set(TrickComponents.CHANGING, to);
    forms.get().sounds().change(to).ifPresent(sound -> play(holder, sound));
    ClipShow.show(
        holder,
        TrickClips.change(
            forms.get().clips(), to, claimed.isPresent(), holder.getMainArm() == Arm.RIGHT));
  }

  private static void tick(final ServerWorld world) {
    final long now = world.getTime();
    for (final Map.Entry<LivingEntity, Long> pressed : new ArrayList<>(PRESSED.entrySet())) {
      final LivingEntity holder = pressed.getKey();
      if (holder.getWorld() != world) {
        continue;
      }
      if (!holder.isAlive() || holder.isRemoved()) {
        PRESSED.remove(holder);
        continue;
      }
      switch (ChangeRules.remembered(
          pressed.getValue(),
          now,
          settings().trickRememberTicks(),
          holder.handSwinging,
          refused(holder))) {
        case WAIT -> {}
        case START -> {
          PRESSED.remove(holder);
          if (holder.getMainHandStack().getItem() instanceof TrickWeaponItem) {
            start(holder, now);
          } else {
            refuse(holder);
          }
        }
        case REFUSE -> {
          PRESSED.remove(holder);
          refuse(holder);
        }
      }
    }
    for (final Map.Entry<LivingEntity, Change> entry : new ArrayList<>(CHANGING.entrySet())) {
      final LivingEntity holder = entry.getKey();
      final Change change = entry.getValue();
      if (holder.getWorld() != world) {
        continue;
      }
      if (!holder.isAlive() || holder.isRemoved() || holder.getMainHandStack() != change.stack()) {
        CHANGING.remove(holder);
        change.stack().remove(TrickComponents.CHANGING);
        change.claimed().ifPresent(claimed -> TrickBlows.giveBack(holder, claimed));
        continue;
      }
      if (ChangeRules.done(change.startedAt(), now, settings().trickChangeTicks())) {
        CHANGING.remove(holder);
        finish(world, holder, change, now);
      }
    }
  }

  private static void finish(
      final ServerWorld world, final LivingEntity holder, final Change change, final long now) {
    final ItemStack stack = change.stack();
    stack.remove(TrickComponents.CHANGING);
    stack.set(TrickComponents.FORM, change.to());
    TrickStamp.stamp(stack, world.getRegistryManager());
    if (holder instanceof PlayerEntity player) {
      player.resetLastAttackedTicks();
    } else {
      PACED.put(holder, now);
    }
    change
        .claimed()
        .map(Landed::victim)
        .map(world::getEntity)
        .filter(LivingEntity.class::isInstance)
        .map(LivingEntity.class::cast)
        .filter(LivingEntity::isAlive)
        .ifPresent(
            target ->
                TrickStamp.forms(world.getRegistryManager(), stack)
                    .ifPresent(
                        forms ->
                            FormStrike.strike(
                                world, holder, target, stack, forms.of(change.to()))));
  }

  private static void play(final Entity holder, final SoundEvent sound) {
    holder
        .getWorld()
        .playSound(
            null,
            holder.getX(),
            holder.getY(),
            holder.getZ(),
            sound,
            holder.getSoundCategory(),
            1.0F,
            1.0F);
  }
}
