package com.grahambartley.nightborn.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.Vec3d;

public record HandShotMark(double x, double y, double z, int trueBlocks) {

  public static final Codec<HandShotMark> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.DOUBLE.fieldOf("x").forGetter(HandShotMark::x),
                      Codec.DOUBLE.fieldOf("y").forGetter(HandShotMark::y),
                      Codec.DOUBLE.fieldOf("z").forGetter(HandShotMark::z),
                      Codec.INT.fieldOf("true_blocks").forGetter(HandShotMark::trueBlocks))
                  .apply(instance, HandShotMark::new));

  public static final PacketCodec<ByteBuf, HandShotMark> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.DOUBLE,
          HandShotMark::x,
          PacketCodecs.DOUBLE,
          HandShotMark::y,
          PacketCodecs.DOUBLE,
          HandShotMark::z,
          PacketCodecs.VAR_INT,
          HandShotMark::trueBlocks,
          HandShotMark::new);

  public static HandShotMark at(final Vec3d origin, final int trueBlocks) {
    return new HandShotMark(origin.x, origin.y, origin.z, trueBlocks);
  }

  public double gravity(final Vec3d now) {
    return HandShot.gravity(now.distanceTo(new Vec3d(x, y, z)), trueBlocks);
  }
}
