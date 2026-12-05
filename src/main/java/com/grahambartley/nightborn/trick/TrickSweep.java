package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.fight.AttackCharge;
import com.grahambartley.nightborn.fight.Sides;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

public final class TrickSweep {

  static final double SIDE = 1.0;
  static final double RISE = 0.25;
  static final double MOST_DISTANCE = 3.0;
  static final float KNOCKBACK = 0.4F;

  private TrickSweep() {}

  public static float damage(final float base, final double ratio) {
    return 1.0F + (float) ratio * base;
  }

  public static boolean swept(
      final boolean struck, final boolean attacker, final boolean ally, final boolean marker) {
    return !struck && !attacker && !ally && !marker;
  }

  public static boolean spared(final boolean teammate, final boolean foe) {
    return teammate || !foe;
  }

  public static boolean foe(
      final boolean sided,
      final boolean sidedFoe,
      final boolean mob,
      final boolean itsTarget,
      final boolean targetsIt) {
    if (sided) {
      return sidedFoe;
    }
    return !mob || itsTarget || targetsIt;
  }

  static boolean foe(final LivingEntity attacker, final LivingEntity other) {
    return foe(
        attacker instanceof Sides,
        attacker instanceof Sides sides && sides.foeOf(other),
        attacker instanceof MobEntity,
        attacker instanceof MobEntity mob && other == mob.getTarget(),
        other instanceof MobEntity theirs && theirs.getTarget() == attacker);
  }

  static void sweep(
      final LivingEntity attacker,
      final LivingEntity victim,
      final DamageSource source,
      final float base) {
    if (!(attacker.getWorld() instanceof ServerWorld world)
        || attacker.isSprinting()
        || !attacker.isOnGround()
        || attacker instanceof PlayerEntity player
            && !AttackCharge.strong(AttackCharge.of(player))) {
      return;
    }
    final double ratio =
        attacker.getAttributes().hasAttribute(EntityAttributes.PLAYER_SWEEPING_DAMAGE_RATIO)
            ? attacker.getAttributeValue(EntityAttributes.PLAYER_SWEEPING_DAMAGE_RATIO)
            : 0.0;
    final float amount = damage(base, ratio);
    final List<LivingEntity> near =
        world.getNonSpectatingEntities(
            LivingEntity.class, victim.getBoundingBox().expand(SIDE, RISE, SIDE));
    TrickBlows.following(
        attacker,
        TrickBlows.Kind.SWEEP,
        () -> {
          for (final LivingEntity other : near) {
            if (swept(
                    other == victim,
                    other == attacker,
                    spared(attacker.isTeammate(other), foe(attacker, other)),
                    other instanceof ArmorStandEntity stand && stand.isMarker())
                && attacker.squaredDistanceTo(other) < MOST_DISTANCE * MOST_DISTANCE) {
              other.takeKnockback(
                  KNOCKBACK,
                  MathHelper.sin(attacker.getYaw() * MathHelper.RADIANS_PER_DEGREE),
                  -MathHelper.cos(attacker.getYaw() * MathHelper.RADIANS_PER_DEGREE));
              other.damage(source, amount);
            }
          }
        });
    world.playSound(
        null,
        attacker.getX(),
        attacker.getY(),
        attacker.getZ(),
        SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
        attacker.getSoundCategory(),
        1.0F,
        1.0F);
    final double dx = -MathHelper.sin(attacker.getYaw() * MathHelper.RADIANS_PER_DEGREE);
    final double dz = MathHelper.cos(attacker.getYaw() * MathHelper.RADIANS_PER_DEGREE);
    world.spawnParticles(
        ParticleTypes.SWEEP_ATTACK,
        attacker.getX() + dx,
        attacker.getBodyY(0.5),
        attacker.getZ() + dz,
        0,
        dx,
        0.0,
        dz,
        0.0);
  }
}
