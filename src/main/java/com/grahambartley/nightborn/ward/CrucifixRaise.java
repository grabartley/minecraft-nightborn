package com.grahambartley.nightborn.ward;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record CrucifixRaise(long raisedUntil, long restUntil, boolean offHand, boolean down) {

  public static final CrucifixRaise NONE = new CrucifixRaise(0L, 0L, false, true);

  public static final String RIGHT_CLIP = "crucifix_raise_right";
  public static final String LEFT_CLIP = "crucifix_raise_left";

  public static final Codec<CrucifixRaise> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("raisedUntil").forGetter(CrucifixRaise::raisedUntil),
                      Codec.LONG.fieldOf("restUntil").forGetter(CrucifixRaise::restUntil),
                      Codec.BOOL.fieldOf("offHand").forGetter(CrucifixRaise::offHand),
                      Codec.BOOL.fieldOf("down").forGetter(CrucifixRaise::down))
                  .apply(instance, CrucifixRaise::new));

  public static final PacketCodec<ByteBuf, CrucifixRaise> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_LONG,
          CrucifixRaise::raisedUntil,
          PacketCodecs.VAR_LONG,
          CrucifixRaise::restUntil,
          PacketCodecs.BOOL,
          CrucifixRaise::offHand,
          PacketCodecs.BOOL,
          CrucifixRaise::down,
          CrucifixRaise::new);

  public boolean raised(final long now) {
    return now < raisedUntil;
  }

  public boolean resting(final long now) {
    return !raised(now) && now < restUntil;
  }

  public boolean ready(final long now) {
    return now >= restUntil && !raised(now);
  }

  public boolean lowering(final long now) {
    return !down && !raised(now);
  }

  public CrucifixRaise settled() {
    return new CrucifixRaise(raisedUntil, restUntil, offHand, true);
  }

  public int restTicksLeft(final long now) {
    return resting(now) ? (int) Math.min(Integer.MAX_VALUE, restUntil - now) : 0;
  }

  public Optional<CrucifixRaise> raise(
      final long now, final boolean inOffHand, final int raiseTicks, final int restTicks) {
    if (!ready(now) || raiseTicks <= 0) {
      return Optional.empty();
    }
    final long until = now + raiseTicks;
    return Optional.of(new CrucifixRaise(until, until + Math.max(0, restTicks), inOffHand, false));
  }

  public CrucifixRaise lowered(final long now, final int restTicks) {
    return raised(now)
        ? new CrucifixRaise(now, now + Math.max(0, restTicks), offHand, false)
        : this;
  }

  public record Step(CrucifixRaise next, boolean lowered, int restTicksLeft, boolean cleared) {}

  public Step step(final long now, final boolean holding, final int restTicks) {
    CrucifixRaise next = raised(now) && !holding ? lowered(now, restTicks) : this;
    final boolean lowering = next.lowering(now);
    final int restLeft = next.restTicksLeft(now);
    if (lowering) {
      next = next.settled();
    }
    return new Step(next, lowering, restLeft, next.ready(now));
  }

  public static String clip(final boolean offHand, final boolean leftHanded) {
    return offHand == leftHanded ? RIGHT_CLIP : LEFT_CLIP;
  }
}
