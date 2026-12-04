package com.grahambartley.nightborn.vampire;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record VisibleState(
    boolean eyesGlowing, boolean feeding, boolean downed, int weakened, boolean powersStopped) {

  public static final int WEAKENED_CAP = 100;

  public static final VisibleState NONE = new VisibleState(false, false, false, 0, false);

  public static final PacketCodec<ByteBuf, VisibleState> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          VisibleState::eyesGlowing,
          PacketCodecs.BOOL,
          VisibleState::feeding,
          PacketCodecs.BOOL,
          VisibleState::downed,
          PacketCodecs.VAR_INT,
          VisibleState::weakened,
          PacketCodecs.BOOL,
          VisibleState::powersStopped,
          VisibleState::new);

  public VisibleState {
    weakened = Math.max(0, Math.min(WEAKENED_CAP, weakened));
  }

  public boolean isWeakened() {
    return weakened > 0;
  }
}
