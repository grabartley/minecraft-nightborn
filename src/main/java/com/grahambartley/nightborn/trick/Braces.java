package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.skill.ClipShow;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.skill.PowerReach;
import com.grahambartley.nightborn.slayer.Charges;
import com.grahambartley.nightborn.slayer.Dashes;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class Braces {

  private static final Map<LivingEntity, Long> LAST_STOP = new WeakHashMap<>();

  private Braces() {}

  public static Optional<TrickBrace> brace(final LivingEntity holder) {
    final ItemStack held = holder.getMainHandStack();
    if (!(held.getItem() instanceof TrickWeaponItem)
        || TrickComponents.changing(held).isPresent()) {
      return Optional.empty();
    }
    return TrickComponents.stats(held).flatMap(forms -> forms.braces(TrickComponents.form(held)));
  }

  public static boolean braced(final LivingEntity holder) {
    return brace(holder).isPresent();
  }

  public static void tick(final LivingEntity holder) {
    if (!(holder.getWorld() instanceof ServerWorld world) || !holder.isAlive()) {
      return;
    }
    final Optional<TrickBrace> brace = brace(holder);
    if (brace.isEmpty()) {
      return;
    }
    if (holder.isSprinting()) {
      holder.setSprinting(false);
    }
    if (!rested(holder, brace.get())) {
      return;
    }
    world
        .getEntitiesByClass(
            LivingEntity.class,
            holder.getBoundingBox().expand(brace.get().reach()),
            vampire -> meets(holder, vampire, brace.get()))
        .stream()
        .min(Comparator.comparingDouble(holder::squaredDistanceTo))
        .ifPresent(vampire -> stop(world, holder, vampire, brace.get()));
  }

  public static boolean stops(final LivingEntity holder, final LivingEntity charger) {
    if (!(holder.getWorld() instanceof ServerWorld world)) {
      return false;
    }
    final Optional<TrickBrace> brace = brace(holder);
    if (brace.isEmpty() || !rested(holder, brace.get()) || !meets(holder, charger, brace.get())) {
      return false;
    }
    stop(world, holder, charger, brace.get());
    return true;
  }

  private static boolean rested(final LivingEntity holder, final TrickBrace brace) {
    final Long last = LAST_STOP.get(holder);
    return last == null || BraceRules.rested(last, holder.getWorld().getTime(), brace.restTicks());
  }

  private static boolean meets(
      final LivingEntity holder, final LivingEntity vampire, final TrickBrace brace) {
    if (vampire == holder || !Vampires.isVampire(vampire) || !PowerReach.touches(holder, vampire)) {
      return false;
    }
    final Vec3d look = holder.getRotationVector();
    final Vec3d to = vampire.getPos().subtract(holder.getPos());
    return BraceRules.meets(
        brace,
        holder.distanceTo(vampire),
        Charges.charging(vampire, brace.chargeTicks()),
        Dashes.aims(vampire, holder, brace.reach()),
        look.x,
        look.z,
        to.x,
        to.z);
  }

  private static void stop(
      final ServerWorld world,
      final LivingEntity holder,
      final LivingEntity vampire,
      final TrickBrace brace) {
    LAST_STOP.put(holder, world.getTime());
    Pounces.stop(vampire);
    Charges.clear(vampire);
    vampire.setVelocity(Vec3d.ZERO);
    vampire.velocityModified = true;
    final ItemStack spear = holder.getMainHandStack();
    final DamageSource source =
        holder instanceof PlayerEntity player
            ? holder.getDamageSources().playerAttack(player)
            : holder.getDamageSources().mobAttack(holder);
    final float damage = EnchantmentHelper.getDamage(world, spear, vampire, source, brace.damage());
    final boolean[] landed = {false};
    TrickBlows.following(
        holder, TrickBlows.Kind.STRIKE, () -> landed[0] = vampire.damage(source, damage));
    if (landed[0]) {
      EnchantmentHelper.onTargetDamaged(world, vampire, source);
      spear.damage(1, holder, EquipmentSlot.MAINHAND);
    }
    Holds.open(holder, vampire, brace.staggerTicks());
    holder.swingHand(Hand.MAIN_HAND, true);
    TrickComponents.stats(spear)
        .ifPresent(
            forms ->
                ClipShow.show(
                    holder, TrickClips.brace(forms.clips(), holder.getMainArm() == Arm.RIGHT)));
    brace
        .stop()
        .ifPresent(
            sound ->
                world.playSound(
                    null,
                    vampire.getX(),
                    vampire.getY(),
                    vampire.getZ(),
                    sound,
                    holder.getSoundCategory(),
                    1.0F,
                    0.9F + holder.getRandom().nextFloat() * 0.2F));
    if (holder instanceof ServerPlayerEntity player) {
      player.sendMessage(Text.translatable("nightborn.trick.brace_stop"), true);
    }
  }
}
