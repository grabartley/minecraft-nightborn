package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BiteGripTest {

  @ParameterizedTest(name = "{0}%: share {1}")
  @CsvSource({"0, 0.0", "50, 0.5", "100, 1.0", "150, 1.0", "-5, 0.0"})
  @DisplayName("the grip reads its struggle as a share of the bar")
  void share(final int struggle, final float share) {
    assertEquals(share, new BiteGrip(1, struggle, true).share(), 1.0E-6F);
  }

  @ParameterizedTest(name = "biter {0}, {1}%, struggles {2}")
  @CsvSource({"7, 42, true", "0, 0, false", "123456, 100, true"})
  @DisplayName("the grip survives the trip to the client")
  void roundTrips(final int biter, final int struggle, final boolean struggles) {
    final BiteGrip grip = new BiteGrip(biter, struggle, struggles);
    final ByteBuf buffer = Unpooled.buffer();
    BiteGrip.PACKET_CODEC.encode(buffer, grip);
    assertEquals(grip, BiteGrip.PACKET_CODEC.decode(buffer));
  }
}
