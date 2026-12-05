package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FormStatsTest {

  private static FormStats parse(final String json) {
    return FormStats.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
  }

  @Test
  @DisplayName("a form with only its damage, pace and strike reads the plain defaults for the rest")
  void defaults() {
    assertEquals(
        new FormStats(5.0F, 0.0F, 12, 0.0, false, 1.0, new ChangeStrike(6.0F, 0.0)),
        parse("{\"damage\": 5, \"attack_ticks\": 12, \"change_strike\": {\"damage\": 6}}"));
  }

  @Test
  @DisplayName("every field is read as written")
  void full() {
    assertEquals(
        new FormStats(7.0F, 2.0F, 20, 1.5, true, 3.0, new ChangeStrike(8.0F, 1.5)),
        parse(
            "{\"damage\": 7, \"vampire_damage\": 2, \"attack_ticks\": 20, \"reach\": 1.5,"
                + " \"sweep\": true, \"window_multiplier\": 3,"
                + " \"change_strike\": {\"damage\": 8, \"reach\": 1.5}}"));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {
        "{\"damage\": 0, \"attack_ticks\": 12, \"change_strike\": {\"damage\": 6}}",
        "{\"damage\": 41, \"attack_ticks\": 12, \"change_strike\": {\"damage\": 6}}",
        "{\"damage\": 5, \"attack_ticks\": 0, \"change_strike\": {\"damage\": 6}}",
        "{\"damage\": 5, \"attack_ticks\": 201, \"change_strike\": {\"damage\": 6}}",
        "{\"damage\": 5, \"attack_ticks\": 12, \"reach\": 9, \"change_strike\": {\"damage\": 6}}",
        "{\"damage\": 5, \"attack_ticks\": 12, \"window_multiplier\": 0.5,"
            + " \"change_strike\": {\"damage\": 6}}",
        "{\"damage\": 5, \"attack_ticks\": 12}"
      })
  @DisplayName("a form out of bounds or missing its strike is refused")
  void refused(final String json) {
    assertTrue(
        FormStats.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).error().isPresent());
  }

  @Test
  @DisplayName("a form crosses the wire unchanged")
  void wire() {
    final FormStats stats =
        new FormStats(7.0F, 2.0F, 20, 1.5, true, 3.0, new ChangeStrike(8.0F, 1.5));
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    FormStats.PACKET_CODEC.encode(buf, stats);
    assertEquals(stats, FormStats.PACKET_CODEC.decode(buf));
  }
}
