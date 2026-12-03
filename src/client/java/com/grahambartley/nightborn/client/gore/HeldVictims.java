package com.grahambartley.nightborn.client.gore;

import com.grahambartley.nightborn.client.state.ClientStateService;
import com.grahambartley.nightborn.client.state.GoreLevel;
import com.grahambartley.nightborn.feeding.BiteGrip;
import com.grahambartley.nightborn.feeding.BiteGrips;
import com.grahambartley.nightborn.gore.GoreRules;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public final class HeldVictims {

  static final double DRAW_RANGE = 48.0;
  static final double THROAT_HEIGHT = 0.85;
  static final double THROAT_TOWARD_BITER = 0.25;
  static final float SIDE_SWING = 75.0F;
  static final float SWING_JITTER = 25.0F;
  static final double SPEED = 0.16;
  static final double SPEED_SPREAD = 0.12;
  static final double LIFT = 0.14;
  static final double LIFT_SPREAD = 0.1;
  static final double JITTER = 0.03;

  private static final Map<Integer, Long> HELD_SINCE = new HashMap<>();
  private static int heldByMe = -1;

  private HeldVictims() {}

  public static void register() {
    ClientTickEvents.END_WORLD_TICK.register(HeldVictims::tick);
  }

  public static Optional<LivingEntity> heldByMe(final MinecraftClient client) {
    return client.world != null
            && client.world.getEntityById(heldByMe) instanceof LivingEntity victim
            && BiteGrips.of(victim).isPresent()
        ? Optional.of(victim)
        : Optional.empty();
  }

  private static void tick(final ClientWorld world) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (client.player == null) {
      return;
    }
    final Vec3d eye = client.gameRenderer.getCamera().getPos();
    final long now = world.getTime();
    final Map<Integer, Long> stillHeld = new HashMap<>();
    heldByMe = -1;
    for (final Entity entity : world.getEntities()) {
      if (!(entity instanceof LivingEntity victim) || !victim.isAlive()) {
        continue;
      }
      final Optional<BiteGrip> grip = BiteGrips.of(victim);
      if (grip.isEmpty()) {
        continue;
      }
      final long since = HELD_SINCE.getOrDefault(victim.getId(), now);
      stillHeld.put(victim.getId(), since);
      if (grip.get().biter() == client.player.getId()) {
        heldByMe = victim.getId();
      }
      if (client.isPaused()) {
        continue;
      }
      victim.limbAnimator.updateLimbs(
          HeldThrash.speed(grip.get().struggles(), grip.get().share()), HeldThrash.MULTIPLIER);
      if (victim.squaredDistanceTo(eye) <= DRAW_RANGE * DRAW_RANGE
          && WoundPulse.shown(
              victim.isInvisible(),
              victim == client.player && client.options.getPerspective().isFirstPerson())) {
        spurt(client, world, victim, world.getEntityById(grip.get().biter()), now - since);
      }
    }
    HELD_SINCE.clear();
    HELD_SINCE.putAll(stillHeld);
  }

  private static void spurt(
      final MinecraftClient client,
      final ClientWorld world,
      final LivingEntity victim,
      final Entity biter,
      final long sinceHeld) {
    final GoreLevel gore = ClientStateService.current().gore();
    final ParticlesMode particles = client.options.getParticles().getValue();
    final DrainSpurt beat =
        DrainSpurt.of(
            gore,
            particles,
            sinceHeld,
            victim.getMaxHealth() <= 0.0F ? 0.0F : victim.getHealth() / victim.getMaxHealth());
    if (beat.drops() == 0) {
      return;
    }
    final Random random = world.random;
    final Vec3d toBiter =
        biter == null
            ? Vec3d.ZERO
            : new Vec3d(biter.getX() - victim.getX(), 0.0, biter.getZ() - victim.getZ())
                .normalize();
    final Vec3d throat =
        victim
            .getPos()
            .add(toBiter.multiply(victim.getWidth() * THROAT_TOWARD_BITER))
            .add(0.0, victim.getHeight() * THROAT_HEIGHT, 0.0);
    final float away =
        biter == null ? random.nextFloat() * 360.0F : GoreRules.sprayYaw(-toBiter.x, -toBiter.z);
    for (int i = 0; i < beat.drops(); i++) {
      final float yaw =
          DrainSpurt.sprayYaw(
              Float.isNaN(away) ? random.nextFloat() * 360.0F : away,
              random.nextBoolean(),
              SIDE_SWING + (random.nextFloat() - 0.5F) * 2.0F * SWING_JITTER);
      final Vec3d velocity =
          BloodSpray.velocity(
                  yaw,
                  SPEED + random.nextDouble() * SPEED_SPREAD,
                  LIFT + random.nextDouble() * LIFT_SPREAD)
              .add(
                  random.nextGaussian() * JITTER,
                  random.nextGaussian() * JITTER,
                  random.nextGaussian() * JITTER);
      BloodParticleFactories.spawnDrop(client, throat, velocity, beat.look());
    }
  }
}
