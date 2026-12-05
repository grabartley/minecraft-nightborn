package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.gun.Fouling;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunTooltipTest {

  @ParameterizedTest(name = "powder {0} of {1}, loaded {2}, {3}: {4}")
  @CsvSource({
    "20, 20, true, CLEAN, loaded",
    "7, 20, false, FOULED, unloaded",
    "0, 30, false, CHOKED, unloaded"
  })
  @DisplayName("the tooltip shows the powder left, whether it is loaded and how fouled it is")
  void lines(
      final int powder,
      final int shotsPerPowder,
      final boolean loaded,
      final Fouling.Stage stage,
      final String load) {
    final Text ball = Text.literal("Silver Ball");
    final List<Text> lines =
        GunTooltip.lines(
            powder, shotsPerPowder, loaded ? Optional.of(ball) : Optional.empty(), stage);
    assertEquals(GunTooltip.KEY + "powder", key(lines.get(0)));
    assertEquals(List.of(powder, shotsPerPowder), args(lines.get(0)));
    assertEquals(GunTooltip.KEY + load, key(lines.get(1)));
    assertEquals(loaded ? List.of(ball) : List.of(), args(lines.get(1)));
    assertEquals(
        GunTooltip.KEY + "fouling." + stage.name().toLowerCase(java.util.Locale.ROOT),
        key(lines.get(2)));
  }

  private static String key(final Text text) {
    return ((TranslatableTextContent) text.getContent()).getKey();
  }

  private static List<Object> args(final Text text) {
    return Arrays.asList(((TranslatableTextContent) text.getContent()).getArgs());
  }
}
