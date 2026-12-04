package com.grahambartley.nightborn.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CloseWheelPayloadTest {

  @ParameterizedTest(name = "{0}")
  @ValueSource(ints = {0, 7, 123456})
  @DisplayName("the entity whose wheel was closed crosses the network unchanged")
  void roundTrips(final int entity) {
    final CloseWheelPayload payload = new CloseWheelPayload(entity);
    final ByteBuf buf = Unpooled.buffer();
    CloseWheelPayload.CODEC.encode(buf, payload);
    assertEquals(payload, CloseWheelPayload.CODEC.decode(buf));
  }
}
