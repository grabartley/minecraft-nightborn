package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.config.TrickSettings;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.ClipShow;
import com.grahambartley.nightborn.sound.NightbornSounds;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Arm;

public final class FormChanges {

  record Change(ItemStack stack, long startedAt, TrickForm to, Optional<UUID> strikeAt) {}

  private static final Map<LivingEntity, Change> CHANGING = new WeakHashMap<>();
  private static final Map<LivingEntity, Long> PRESSED = new WeakHashMap<>();
  private static final Map<LivingEntity, Long> CHANGED_AT = new WeakHashMap<>();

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
    return CHANGING.containsKey(holder) || PRESSED.containsKey(holder);
  }

  public static boolean changedAt(final LivingEntity holder, final long tick) {
    final Long at = CHANGED_AT.get(holder);
    return at != null && at == tick;
  }

  static boolean refused(final LivingEntity holder) {
    return ChangeRules.refused(
        Holds.still(holder),
        Downed.helpless(holder),
        GunItem.reloading(holder) || HandCrossbowItem.reloading(holder));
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
    if (forms.isEmpty()) {
      refuse(holder);
      return;
    }
    final TrickForm to = TrickComponents.form(stack).other();
    final Optional<UUID> strikeAt =
        TrickBlows.claim(holder, now, settings().trickStrikeTicks()).map(Landed::victim);
    CHANGING.put(holder, new Change(stack, now, to, strikeAt));
    stack.set(TrickComponents.CHANGING, to);
    forms.get().sounds().change(to).ifPresent(sound -> play(holder, sound));
    ClipShow.show(
        holder,
        TrickClips.change(
            forms.get().clips(), to, strikeAt.isPresent(), holder.getMainArm() == Arm.RIGHT));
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
    CHANGED_AT.put(holder, now);
    if (holder instanceof PlayerEntity player) {
      player.resetLastAttackedTicks();
    }
    change
        .strikeAt()
        .map(world::getEntity)
        .filter(LivingEntity.class::isInstance)
        .map(LivingEntity.class::cast)
        .filter(LivingEntity::isAlive)
        .ifPresent(
            target ->
                TrickStamp.forms(world.getRegistryManager(), stack)
                    .ifPresent(
                        forms -> strike(world, holder, target, stack, forms.of(change.to()))));
  }

  private static void strike(
      final ServerWorld world,
      final LivingEntity holder,
      final LivingEntity target,
      final ItemStack stack,
      final FormStats form) {
    final double reach =
        ChangeRules.strikeReach(
            holder.getAttributes().hasAttribute(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                ? holder.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                : ChangeRules.PLAIN_REACH + form.reach(),
            form.reach(),
            form.changeStrike().reach());
    if (!ChangeRules.inReach(target.getBoundingBox().squaredMagnitude(holder.getEyePos()), reach)) {
      return;
    }
    final DamageSource source =
        holder instanceof PlayerEntity player
            ? holder.getDamageSources().playerAttack(player)
            : holder.getDamageSources().mobAttack(holder);
    final float damage =
        EnchantmentHelper.getDamage(world, stack, target, source, form.changeStrike().damage());
    final boolean[] landed = {false};
    TrickBlows.following(
        holder, TrickBlows.Kind.STRIKE, () -> landed[0] = target.damage(source, damage));
    if (landed[0]) {
      EnchantmentHelper.onTargetDamaged(world, target, source);
      stack.damage(2, holder, EquipmentSlot.MAINHAND);
    }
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
