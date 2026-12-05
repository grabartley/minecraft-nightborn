package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ChangeStrikeTest {

  @ParameterizedTest(name = "{0}: {1} at {2}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"damage\": 6} | 6.0 | 0.0",
        "{\"damage\": 8, \"reach\": 1.5} | 8.0 | 1.5",
        "{\"damage\": 0, \"reach\": 8} | 0.0 | 8.0"
      })
  @DisplayName("a strike reads its damage, and its reach or none")
  void parse(final String json, final float damage, final double reach) {
    assertEquals(
        new ChangeStrike(damage, reach),
        ChangeStrike.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {"{}", "{\"damage\": -1}", "{\"damage\": 41}", "{\"damage\": 6, \"reach\": 9}"})
  @DisplayName("a strike with no damage, or out of bounds, is refused")
  void refused(final String json) {
    assertTrue(
        ChangeStrike.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .error()
            .isPresent());
  }

  @ParameterizedTest(name = "{0} at {1}")
  @CsvSource({"6.0, 0.0", "8.0, 1.5"})
  @DisplayName("a strike crosses the wire unchanged")
  void wire(final float damage, final double reach) {
    final ChangeStrike strike = new ChangeStrike(damage, reach);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    ChangeStrike.PACKET_CODEC.encode(buf, strike);
    assertEquals(strike, ChangeStrike.PACKET_CODEC.decode(buf));
  }
}
