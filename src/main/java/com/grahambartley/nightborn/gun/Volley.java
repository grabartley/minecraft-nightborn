package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.config.MusketoonSettings;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class Volley {

  static final double ENTRY_BACKSET = 0.05;

  private Volley() {}

  public static ShotEntity fire(
      final ServerWorld world,
      final LivingEntity shooter,
      final ItemStack gun,
      final ItemStack round,
      final Vec3d aim,
      final double halfAngle,
      final MusketoonSettings settings) {
    final Vec3d eye = shooter.getEyePos();
    final VolleyHits<Entity> hits = new VolleyHits<>();
    for (int pellet = 0; pellet < settings.pellets(); pellet++) {
      final Vec3d heading =
          PelletCone.pellet(
              aim, halfAngle, shooter.getRandom().nextDouble(), shooter.getRandom().nextDouble());
      fly(world, shooter, eye, heading, settings, hits);
    }
    ShotEntity first = null;
    for (final VolleyHits.Struck<Entity> struck : hits.struck()) {
      final Vec3d heading = struck.first().subtract(eye);
      final ShotEntity shot =
          new ShotEntity(
              world,
              shooter,
              round,
              gun,
              struck.first().subtract(heading.normalize().multiply(ENTRY_BACKSET)),
              heading);
      if (first == null) {
        first = shot;
      }
      shot.strike(struck.target(), struck.first(), struck.damage());
      if (struck.knocks(settings.knockdownPellets())
          && struck.target() instanceof LivingEntity living
          && living.isAlive()) {
        knock(living, struck.first().subtract(eye), settings);
      }
    }
    return first != null ? first : new ShotEntity(world, shooter, round, gun, eye, aim);
  }

  public static void kick(final LivingEntity shooter, final Vec3d aim, final double blocks) {
    shooter.addVelocity(Shove.along(aim.negate(), blocks));
    shooter.velocityModified = true;
  }

  static boolean inFlight(final LivingEntity target) {
    return !target.isOnGround()
        || Pounces.pouncing(target)
        || BatForm.isBat(target)
        || WingedForm.on(target)
        || Levitation.isLevitating(target);
  }

  private static void fly(
      final ServerWorld world,
      final LivingEntity shooter,
      final Vec3d eye,
      final Vec3d heading,
      final MusketoonSettings settings,
      final VolleyHits<Entity> hits) {
    final Vec3d end = eye.add(heading.multiply(settings.spentBlocks()));
    final BlockHitResult block =
        world.raycast(
            new RaycastContext(
                eye,
                end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                shooter));
    final Vec3d stop = block.getType() == HitResult.Type.MISS ? end : block.getPos();
    final EntityHitResult entity =
        ProjectileUtil.raycast(
            shooter,
            eye,
            stop,
            new Box(eye, stop).expand(1.0),
            candidate ->
                candidate != shooter
                    && !candidate.isSpectator()
                    && candidate.canHit()
                    && !shooter.isConnectedThroughVehicle(candidate),
            eye.squaredDistanceTo(stop));
    if (entity != null) {
      hits.land(
          entity.getEntity(),
          settings.pelletDamage()
              * PelletFalloff.share(
                  eye.distanceTo(entity.getPos()),
                  settings.trueBlocks(),
                  settings.quarterBlocks(),
                  settings.spentBlocks()),
          entity.getPos());
      return;
    }
    if (block.getType() != HitResult.Type.MISS) {
      final Vec3d at = block.getPos();
      world.spawnParticles(
          new BlockStateParticleEffect(
              ParticleTypes.BLOCK, world.getBlockState(block.getBlockPos())),
          at.x,
          at.y,
          at.z,
          2,
          0.02,
          0.02,
          0.02,
          0.05);
    }
  }

  private static void knock(
      final LivingEntity target, final Vec3d heading, final MusketoonSettings settings) {
    final double resisted =
        Math.max(
            0.0, 1.0 - target.getAttributeValue(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE));
    final double lift = Math.max(0.0, target.getVelocity().y);
    final Vec3d shove = Shove.launched(heading, settings.knockbackBlocks() * resisted, lift);
    target.setVelocity(shove.x, target.getVelocity().y, shove.z);
    target.velocityModified = true;
    if (VolleyHits.downs(Vampires.isVampire(target), inFlight(target))) {
      Pounces.stop(target);
      Grounding.start(target, settings.groundTicks());
    }
  }
}
