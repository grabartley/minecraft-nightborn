package com.grahambartley.nightborn.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.gore.Gore;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GorePayloadTest {

  @ParameterizedTest(name = "entity {0}, {1}, yaw {2}, entry {3}")
  @CsvSource({
    "0, BITE, 0, 0.5",
    "42, STAKED, -90, 0",
    "2147483647, DRAINED, 179.5, 1",
    "7, SILVER, NaN, 0.5",
    "9, SHOT, 30, 0.85"
  })
  @DisplayName(
      "the victim, the kind of gore, the spray direction and the entry height cross the network unchanged")
  void roundTrips(final int entityId, final Gore gore, final float yaw, final float entry) {
    final ByteBuf buf = Unpooled.buffer();
    GorePayload.CODEC.encode(buf, new GorePayload(entityId, gore, yaw, entry));
    assertEquals(new GorePayload(entityId, gore, yaw, entry), GorePayload.CODEC.decode(buf));
  }
}
