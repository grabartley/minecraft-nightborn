package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import java.util.stream.Stream;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class RegrowTest {

  static Stream<Regrow> regrows() {
    return Stream.of(Regrow.start(24_000), new Regrow(0, 1), new Regrow(1_234, 24_000));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("regrows")
  @DisplayName("a regrow timer is saved and read back unchanged")
  void saved(final Regrow regrow) {
    assertEquals(
        regrow,
        Regrow.CODEC
            .parse(
                JsonOps.INSTANCE, Regrow.CODEC.encodeStart(JsonOps.INSTANCE, regrow).getOrThrow())
            .getOrThrow());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("regrows")
  @DisplayName("a regrow timer crosses the network unchanged")
  void synced(final Regrow regrow) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    Regrow.PACKET_CODEC.encode(buf, regrow);
    assertEquals(regrow, Regrow.PACKET_CODEC.decode(buf));
  }

  @ParameterizedTest(name = "left {0} of {1}: {2} of {3}")
  @CsvSource({"25, 24, 24, 24", "1, 0, 1, 1", "-3, 10, 0, 10", "5, -2, 1, 1", "7, 10, 7, 10"})
  @DisplayName("a timer never has more left than its total, less than none, or a total under one")
  void clamped(final int left, final int total, final int keptLeft, final int keptTotal) {
    assertEquals(keptLeft, new Regrow(left, total).left());
    assertEquals(keptTotal, new Regrow(left, total).total());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(ints = {1, 1200, 24_000})
  @DisplayName("a new timer has its whole time left and nothing grown")
  void start(final int total) {
    assertEquals(new Regrow(total, total), Regrow.start(total));
    assertEquals(0.0F, Regrow.start(total).grown());
  }

  @Test
  @DisplayName("a whole timer is already done and fully grown")
  void whole() {
    assertEquals(true, Regrow.whole().done());
    assertEquals(1.0F, Regrow.whole().grown());
  }

  @ParameterizedTest(name = "left {0} advanced {1}: {2}")
  @CsvSource({"1000, 20, 980", "1000, 0, 1000", "10, 20, 0", "1000, -5, 1000"})
  @DisplayName("advancing counts the time down and never below zero or back up")
  void advanced(final int left, final int ticks, final int expected) {
    assertEquals(new Regrow(expected, 1000), new Regrow(left, 1000).advanced(ticks));
  }

  @ParameterizedTest(name = "left {0} of 1000 less a share {1}: {2}")
  @CsvSource({"1000, 0.1, 900", "50, 0.1, 0", "500, 0.0, 500", "500, -1.0, 500", "1000, 1.0, 0"})
  @DisplayName("a share comes off the whole time, so the same share always saves the same time")
  void shortened(final int left, final double share, final int expected) {
    assertEquals(new Regrow(expected, 1000), new Regrow(left, 1000).shortened(share));
  }

  @ParameterizedTest(name = "left {0} of 1000: grown {1}, done {2}")
  @CsvSource({"1000, 0.0, false", "500, 0.5, false", "1, 0.999, false", "0, 1.0, true"})
  @DisplayName("grown is the share of the time already passed, and done is nothing left")
  void grown(final int left, final float grown, final boolean done) {
    assertEquals(grown, new Regrow(left, 1000).grown(), 0.0001F);
    assertEquals(done, new Regrow(left, 1000).done());
  }
}
