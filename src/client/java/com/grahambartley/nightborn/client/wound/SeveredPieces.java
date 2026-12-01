package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.client.gore.BloodSpray;
import com.grahambartley.nightborn.client.gore.WoundBleeds;
import com.grahambartley.nightborn.client.state.ClientStateService;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.WoundSite;
import com.grahambartley.nightborn.particle.DecalSurface;
import com.grahambartley.nightborn.render.RigArmorLayer;
import com.grahambartley.nightborn.smoke.SmokeParticles;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;

public final class SeveredPieces {

  static final int LIMIT = 24;
  static final double WATCH_RANGE = 64.0;
  static final double THROW_SPEED = 0.18;
  static final double THROW_LIFT = 0.14;
  static final float SPIN = 24.0F;
  static final long BLOW_TICKS = 10L;
  static final float PLAYER_HEIGHT = 1.8F;
  static final float PLAYER_DRAW_SCALE = 0.9375F;
  static final double LOWEST_FALL = 64.0;

  private record Blow(float yaw, long at) {}

  private static final List<SeveredPiece> PIECES = new ArrayList<>();
  private static final Map<Integer, BodyState> SEEN = new HashMap<>();
  private static final Map<Integer, Blow> BLOWS = new HashMap<>();

  private SeveredPieces() {}

  public static void register() {
    ClientTickEvents.END_WORLD_TICK.register(SeveredPieces::tick);
    WorldRenderEvents.AFTER_ENTITIES.register(SeveredPieceRenderer::render);
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
  }

  public static void blow(final Entity entity, final float yaw) {
    if (!Float.isNaN(yaw)) {
      BLOWS.put(entity.getId(), new Blow(yaw, entity.getWorld().getTime()));
    }
  }

  static List<SeveredPiece> pieces() {
    return PIECES;
  }

  private static void clear() {
    PIECES.clear();
    SEEN.clear();
    BLOWS.clear();
  }

  private static void tick(final ClientWorld world) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (client.isPaused() || client.player == null) {
      return;
    }
    final long now = world.getTime();
    final Vec3d eye = client.gameRenderer.getCamera().getPos();
    final Set<Integer> present = new HashSet<>();
    for (final Entity entity : world.getEntities()) {
      if (!(entity instanceof LivingEntity living)
          || living.squaredDistanceTo(eye) > WATCH_RANGE * WATCH_RANGE) {
        continue;
      }
      final BodyState body = Dismemberment.state(living);
      final BodyState before = SEEN.get(living.getId());
      if (body.whole() && before == null) {
        continue;
      }
      present.add(living.getId());
      for (final BodyPart part : NewCuts.of(before, body, now)) {
        spawn(world, living, part, now);
      }
      SEEN.put(living.getId(), body);
    }
    SEEN.keySet().retainAll(present);
    BLOWS.values().removeIf(blow -> now - blow.at() > BLOW_TICKS);
    advance(world);
  }

  private static void spawn(
      final ClientWorld world, final LivingEntity living, final BodyPart part, final long now) {
    final Optional<WoundLook> look = WoundLook.ofPiece(ClientStateService.current().gore());
    final Optional<RigSource> source = RigSource.of(living);
    if (look.isEmpty() || source.isEmpty() || living.isInvisible()) {
      return;
    }
    final BakedGeoModel model = GeckoLibCache.getBakedModels().get(source.get().geo());
    final Optional<GeoBone> bone =
        model == null
            ? Optional.empty()
            : RigBodies.of(source.get().geo()).part(part).flatMap(rig -> model.getBone(rig.bone()));
    if (bone.isEmpty()) {
      return;
    }
    final Random random = world.random;
    final Blow blow = BLOWS.get(living.getId());
    final Vec3d out =
        blow != null
            ? BloodSpray.velocity(blow.yaw(), THROW_SPEED, THROW_LIFT)
            : WoundSite.outward(part, living.bodyYaw)
                .multiply(1.0, 0.0, 1.0)
                .normalize()
                .multiply(THROW_SPEED)
                .add(0.0, THROW_LIFT, 0.0);
    final float scale = living.getHeight() / PLAYER_HEIGHT * PLAYER_DRAW_SCALE;
    PIECES.add(
        new SeveredPiece(
            source.get(),
            part,
            look.get(),
            Vampires.isVampire(living),
            living.bodyYaw,
            scale,
            PieceShape.of(bone.get(), b -> RigArmorLayer.anchor(b.getName())),
            PieceFlight.thrown(
                WoundBleeds.site(world, living, part),
                out.add(living.getVelocity()),
                (random.nextFloat() - 0.5F) * 2.0F * SPIN,
                (random.nextFloat() - 0.5F) * 2.0F * SPIN)));
    while (PIECES.size() > LIMIT) {
      PIECES.removeFirst();
    }
  }

  private static void advance(final ClientWorld world) {
    final Iterator<SeveredPiece> pieces = PIECES.iterator();
    while (pieces.hasNext()) {
      final SeveredPiece piece = pieces.next();
      final PieceLife life = piece.life();
      final PieceFlight flight = piece.flight();
      final Vec3d at = flight.pos();
      if (life.over()
          || at.y < world.getBottomY() - LOWEST_FALL
          || !world.getFluidState(BlockPos.ofFloored(at)).isEmpty()) {
        pieces.remove();
        continue;
      }
      if (life.crumbling()) {
        crumble(world, at);
      }
      final double rest = piece.shape().halfDepth() * piece.scale();
      final OptionalDouble floor =
          DecalSurface.floorBelow(world, at, 2)
              .map(ground -> OptionalDouble.of(ground.y + rest))
              .orElse(OptionalDouble.empty());
      final Vec3d step = flight.velocity();
      piece.advance(
          flight.step(
              floor,
              solid(world, at.add(step.x, 0.0, 0.0)),
              solid(world, at.add(0.0, 0.0, step.z))));
    }
  }

  private static boolean solid(final ClientWorld world, final Vec3d at) {
    final BlockPos pos = BlockPos.ofFloored(at);
    return !world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
  }

  private static void crumble(final ClientWorld world, final Vec3d at) {
    final Random random = world.random;
    world.addParticle(
        SmokeParticles.VAMPIRE_SMOKE,
        at.x + random.nextGaussian() * 0.1,
        at.y + random.nextDouble() * 0.2,
        at.z + random.nextGaussian() * 0.1,
        0.0,
        0.03,
        0.0);
    world.addParticle(
        ParticleTypes.ASH,
        at.x + random.nextGaussian() * 0.15,
        at.y + random.nextDouble() * 0.2,
        at.z + random.nextGaussian() * 0.15,
        0.0,
        0.0,
        0.0);
  }
}
