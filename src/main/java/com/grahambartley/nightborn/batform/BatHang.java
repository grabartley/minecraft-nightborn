package com.grahambartley.nightborn.batform;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.challenge.Deed;
import com.grahambartley.nightborn.challenge.DeedKinds;
import com.grahambartley.nightborn.challenge.Deeds;
import com.grahambartley.nightborn.network.ReleaseBatHangPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class BatHang {

  public static final AttachmentType<BlockPos> TYPE =
      AttachmentRegistry.create(
          Identifier.of(Nightborn.MOD_ID, "bat_hang"),
          builder ->
              builder
                  .persistent(BlockPos.CODEC)
                  .syncWith(BlockPos.PACKET_CODEC.cast(), AttachmentSyncPredicate.all()));

  static final AttachmentType<Long> SINCE =
      AttachmentRegistry.create(Identifier.of(Nightborn.MOD_ID, "bat_hang_since"));

  private BatHang() {}

  static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        ReleaseBatHangPayload.ID, (payload, context) -> release(context.player()));
  }

  public static boolean isHanging(final Entity entity) {
    return entity.hasAttached(TYPE);
  }

  public static Optional<BlockPos> anchor(final Entity entity) {
    return Optional.ofNullable(entity.getAttached(TYPE));
  }

  static ActionResult use(final PlayerEntity player, final World world, final BlockHitResult hit) {
    final BlockPos anchor = hit.getBlockPos();
    if (!BatHangRules.grips(
        hit.getSide() == Direction.DOWN,
        isHanging(player),
        player.getBoundingBox().maxY,
        anchor.getY())) {
      return ActionResult.FAIL;
    }
    final BlockHitResult path =
        world.raycast(
            new RaycastContext(
                player.getEyePos(),
                hit.getPos(),
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player));
    if (!BatHangRules.unblocked(
        path.getType() == HitResult.Type.MISS, path.getBlockPos(), anchor)) {
      return ActionResult.FAIL;
    }
    if (!clear(player, anchor)) {
      return ActionResult.FAIL;
    }
    if (player instanceof ServerPlayerEntity server) {
      hang(server, anchor);
    }
    return ActionResult.SUCCESS;
  }

  public static boolean hang(final ServerPlayerEntity player, final BlockPos anchor) {
    if (!clear(player, anchor)) {
      return false;
    }
    final Vec3d spot = BatHangRules.spot(anchor);
    player.requestTeleport(spot.x, spot.y, spot.z);
    player.setVelocity(Vec3d.ZERO);
    player.setAttached(TYPE, anchor);
    player.setAttached(SINCE, player.getWorld().getTimeOfDay());
    return true;
  }

  private static boolean clear(final PlayerEntity player, final BlockPos anchor) {
    final World world = player.getWorld();
    return holds(world, anchor)
        && world.isSpaceEmpty(player, BatForm.dimensions().getBoxAt(BatHangRules.spot(anchor)));
  }

  public static void release(final Entity entity) {
    if (isHanging(entity)) {
      entity.removeAttached(TYPE);
    }
    entity.removeAttached(SINCE);
  }

  static void tick(final ServerPlayerEntity player) {
    anchor(player)
        .filter(anchor -> !holds(player.getWorld(), anchor))
        .ifPresent(anchor -> release(player));
    final Long since = player.getAttached(SINCE);
    if (since != null
        && isHanging(player)
        && BatHangRules.hungThroughNight(since, player.getWorld().getTimeOfDay())) {
      player.removeAttached(SINCE);
      Deeds.record(player, Deed.of(DeedKinds.HUNG_THROUGH_NIGHT));
    }
  }

  public static void afterMove(final ServerPlayerEntity player) {
    anchor(player)
        .filter(anchor -> BatHangRules.slips(player.getPos().distanceTo(BatHangRules.spot(anchor))))
        .ifPresent(anchor -> release(player));
  }

  private static boolean holds(final World world, final BlockPos anchor) {
    return world.getBlockState(anchor).isSideSolidFullSquare(world, anchor, Direction.DOWN);
  }
}
