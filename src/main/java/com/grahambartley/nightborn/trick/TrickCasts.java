package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.skill.ClipShow;
import com.grahambartley.nightborn.sound.NightbornSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public final class TrickCasts {

  record Winding(ItemStack stack, long startedAt, TrickForms forms, TrickCast cast) {}

  static final double AIM_HEIGHT = 0.5;

  private static final Map<LivingEntity, Winding> WINDING = new WeakHashMap<>();
  private static final Map<LivingEntity, Long> READY_AT = new WeakHashMap<>();
  private static final Map<String, List<Item>> KIN = new HashMap<>();

  private TrickCasts() {}

  static void register() {
    ServerTickEvents.END_WORLD_TICK.register(TrickCasts::tick);
    AttackEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) ->
            castsNow(player) ? ActionResult.FAIL : ActionResult.PASS);
  }

  public static Optional<TrickCast> cast(final LivingEntity holder) {
    final ItemStack held = holder.getMainHandStack();
    return TrickStamp.forms(holder.getRegistryManager(), held)
        .filter(forms -> forms.casts(TrickComponents.form(held)))
        .flatMap(TrickForms::cast);
  }

  public static boolean castsNow(final LivingEntity holder) {
    return cast(holder).isPresent();
  }

  public static boolean casting(final LivingEntity holder) {
    return WINDING.containsKey(holder);
  }

  public static boolean cooling(final LivingEntity holder) {
    return READY_AT.getOrDefault(holder, Long.MIN_VALUE) > holder.getWorld().getTime();
  }

  public static boolean opensLong(final LivingEntity holder) {
    final boolean casts =
        TrickStamp.forms(holder.getRegistryManager(), holder.getMainHandStack())
            .flatMap(TrickForms::cast)
            .isPresent();
    return CastRules.opensLong(casts, cooling(holder));
  }

  public static boolean start(final LivingEntity holder) {
    final ItemStack held = holder.getMainHandStack();
    final Optional<TrickForms> forms = TrickStamp.forms(holder.getRegistryManager(), held);
    switch (CastRules.start(
        castsNow(holder),
        casting(holder),
        FormChanges.refused(holder) || holder.isSpectator(),
        FormChanges.busy(holder),
        cooling(holder))) {
      case START -> {
        final TrickCast cast = forms.flatMap(TrickForms::cast).orElseThrow();
        WINDING.put(holder, new Winding(held, holder.getWorld().getTime(), forms.get(), cast));
        cast.windup().ifPresent(sound -> play(holder, sound));
        show(holder, forms.get(), TrickClips.Cast.WINDUP);
        return true;
      }
      case REFUSE -> play(holder, NightbornSounds.TRICK_REFUSED);
      case NOT_A_CAST -> {}
    }
    return false;
  }

  static void finish(
      @Nullable final LivingEntity owner,
      final ItemStack stack,
      final TrickForms forms,
      final boolean caught) {
    stack.set(TrickComponents.FORM, TrickForm.SHORT);
    TrickStamp.stamp(stack, forms);
    if (caught && owner != null && owner.isAlive()) {
      show(owner, forms, TrickClips.Cast.HAUL);
    }
  }

  private static void tick(final ServerWorld world) {
    final long now = world.getTime();
    for (final Map.Entry<LivingEntity, Winding> entry : new ArrayList<>(WINDING.entrySet())) {
      final LivingEntity holder = entry.getKey();
      final Winding winding = entry.getValue();
      if (holder.getWorld() != world) {
        continue;
      }
      if (!holder.isAlive()
          || holder.isRemoved()
          || holder.getMainHandStack() != winding.stack()
          || FormChanges.refused(holder)) {
        WINDING.remove(holder);
        ClipShow.stop(holder);
        continue;
      }
      if (holder instanceof MobEntity mob) {
        brace(mob);
      }
      if (CastRules.released(winding.startedAt(), now, winding.cast().windupTicks())) {
        WINDING.remove(holder);
        release(world, holder, winding, now);
      }
    }
  }

  private static void brace(final MobEntity mob) {
    mob.getNavigation().stop();
    final LivingEntity target = mob.getTarget();
    if (target != null) {
      mob.getLookControl().lookAt(target, 30.0F, 30.0F);
    }
  }

  private static void release(
      final ServerWorld world, final LivingEntity holder, final Winding winding, final long now) {
    final TrickCast cast = winding.cast();
    final CastChainEntity chain =
        new CastChainEntity(world, holder, winding.stack(), winding.forms());
    final Vec3d heading = heading(holder);
    chain.setVelocity(heading.x, heading.y, heading.z, (float) cast.speed(), 0.0F);
    world.spawnEntity(chain);
    READY_AT.put(holder, now + cast.cooldownTicks());
    if (holder instanceof PlayerEntity player
        && winding.stack().getItem() instanceof TrickWeaponItem thrown) {
      for (final Item item : KIN.computeIfAbsent(thrown.model(), TrickCasts::kin)) {
        player.getItemCooldownManager().set(item, cast.cooldownTicks());
      }
    }
    cast.release().ifPresent(sound -> play(holder, sound));
    show(holder, winding.forms(), TrickClips.Cast.CAST);
  }

  private static List<Item> kin(final String model) {
    return Registries.ITEM.stream()
        .filter(item -> item instanceof TrickWeaponItem kin && kin.model().equals(model))
        .toList();
  }

  static Vec3d heading(final LivingEntity holder) {
    if (holder instanceof MobEntity mob && mob.getTarget() != null) {
      final LivingEntity target = mob.getTarget();
      return target
          .getPos()
          .add(0.0, target.getHeight() * AIM_HEIGHT, 0.0)
          .subtract(holder.getEyePos())
          .normalize();
    }
    return holder.getRotationVec(1.0F);
  }

  private static void show(
      final LivingEntity holder, final TrickForms forms, final TrickClips.Cast stage) {
    ClipShow.show(holder, TrickClips.cast(forms.clips(), stage, holder.getMainArm() == Arm.RIGHT));
  }

  static void play(final Entity at, final SoundEvent sound) {
    at.getWorld()
        .playSound(null, at.getX(), at.getY(), at.getZ(), sound, at.getSoundCategory(), 1.0F, 1.0F);
  }
}
