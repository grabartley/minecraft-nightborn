package com.grahambartley.nightborn.client.gore;

import com.grahambartley.nightborn.client.HeldGrips;
import com.grahambartley.nightborn.client.state.ClientStateService;
import com.grahambartley.nightborn.gore.GoreRules;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

final class DrainSpurts {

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

  private DrainSpurts() {}

  static void register() {
    ClientTickEvents.END_WORLD_TICK.register(DrainSpurts::tick);
  }

  private static void tick(final ClientWorld world) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (client.isPaused() || client.player == null) {
      return;
    }
    final Vec3d eye = client.gameRenderer.getCamera().getPos();
    for (final HeldGrips.Held held : HeldGrips.held()) {
      final LivingEntity victim = held.victim();
      if (victim.squaredDistanceTo(eye) <= DRAW_RANGE * DRAW_RANGE
          && WoundPulse.shown(
              victim.isInvisible(),
              victim == client.player && client.options.getPerspective().isFirstPerson())) {
        spurt(client, world, victim, held.biter(), held.sinceHeld());
      }
    }
  }

  private static void spurt(
      final MinecraftClient client,
      final ClientWorld world,
      final LivingEntity victim,
      final Entity biter,
      final long sinceHeld) {
    final DrainSpurt beat =
        DrainSpurt.of(
            ClientStateService.current().gore(),
            client.options.getParticles().getValue(),
            sinceHeld,
            victim.getMaxHealth() <= 0.0F ? 0.0F : victim.getHealth() / victim.getMaxHealth());
    if (beat.drops() == 0) {
      return;
    }
    final Random random = world.random;
    final Vec3d toBiter =
        new Vec3d(biter.getX() - victim.getX(), 0.0, biter.getZ() - victim.getZ()).normalize();
    final Vec3d throat =
        victim
            .getPos()
            .add(toBiter.multiply(victim.getWidth() * THROAT_TOWARD_BITER))
            .add(0.0, victim.getHeight() * THROAT_HEIGHT, 0.0);
    final float away = GoreRules.sprayYaw(-toBiter.x, -toBiter.z);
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
