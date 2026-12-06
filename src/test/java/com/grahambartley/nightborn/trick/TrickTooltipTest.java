package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Optional;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickTooltipTest {

  static final Identifier SOUND = Identifier.of("nightborn", "item.saw_blade.open");
  static final TrickForms SAW =
      new TrickForms(
          new FormStats(5.0F, 2.0F, 12, 0.0, false, 3.0, new ChangeStrike(6.0F, 0.0)),
          new FormStats(7.0F, 2.0F, 20, 1.5, true, 3.0, new ChangeStrike(8.0F, 1.5)),
          "saw_blade",
          new TrickSounds(SOUND, SOUND, Optional.empty()));

  static String key(final Text line) {
    final Text inner = line.getSiblings().isEmpty() ? line : line.getSiblings().get(0);
    return ((TranslatableTextContent) inner.getContent()).getKey();
  }

  @ParameterizedTest(name = "drawn {0}")
  @CsvSource({"SHORT, GOLD, GRAY", "LONG, GRAY, GOLD"})
  @DisplayName("the tooltip shows both forms, the drawn one in gold, and the key")
  void lines(final TrickForm drawn, final Formatting shortColour, final Formatting longColour) {
    final List<Text> lines = TrickTooltip.lines(SAW, drawn);
    assertEquals(
        List.of(
            "tooltip.nightborn.trick.short",
            "tooltip.nightborn.trick.damage",
            "tooltip.nightborn.trick.pace",
            "tooltip.nightborn.trick.change_strike",
            "tooltip.nightborn.trick.long",
            "tooltip.nightborn.trick.damage",
            "tooltip.nightborn.trick.pace",
            "tooltip.nightborn.trick.reach",
            "tooltip.nightborn.trick.sweep",
            "tooltip.nightborn.trick.change_strike",
            "tooltip.nightborn.trick.change"),
        lines.stream().map(TrickTooltipTest::key).toList());
    assertEquals(shortColour.getColorValue(), lines.get(0).getStyle().getColor().getRgb());
    assertEquals(longColour.getColorValue(), lines.get(4).getStyle().getColor().getRgb());
  }

  @ParameterizedTest(name = "{0} shows as {1}")
  @CsvSource({"1.6666666, 1.67", "1.0, 1", "1.5, 1.5"})
  @DisplayName("numbers show as the game shows attribute values")
  void number(final double value, final String shown) {
    assertEquals(shown, TrickTooltip.number(value));
  }

  @Test
  @DisplayName("a cast form shows its reach, hold and wait in place of pace and change strike")
  void castLines() {
    final TrickForms chain =
        new TrickForms(
            new FormStats(4.0F, 2.0F, 16, 1.5, false, 3.0, new ChangeStrike(5.0F, 1.5)),
            new FormStats(2.0F, 2.0F, 20, 0.0, false, 1.0, new ChangeStrike(0.0F, 0.0)),
            "silver_chain",
            new TrickSounds(SOUND, SOUND, Optional.empty()),
            Optional.of(new TrickCast(20, 300, 12.0, 1.5, 60, SOUND, SOUND, SOUND, SOUND)));
    final List<Text> lines = TrickTooltip.lines(chain, TrickForm.LONG);
    assertEquals(
        List.of(
            "tooltip.nightborn.trick.short",
            "tooltip.nightborn.trick.damage",
            "tooltip.nightborn.trick.pace",
            "tooltip.nightborn.trick.reach",
            "tooltip.nightborn.trick.change_strike",
            "tooltip.nightborn.trick.long",
            "tooltip.nightborn.trick.damage",
            "tooltip.nightborn.trick.cast",
            "tooltip.nightborn.trick.cast_ready",
            "tooltip.nightborn.trick.change"),
        lines.stream().map(TrickTooltipTest::key).toList());
  }

  @ParameterizedTest(name = "braced {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a braced long form shows the brace's reach and stagger before its change strike")
  void braceLine(final boolean braced) {
    final TrickForms spear =
        new TrickForms(
            new FormStats(4.0F, 2.0F, 14, 1.0, false, 3.0, new ChangeStrike(5.0F, 1.0)),
            new FormStats(6.0F, 2.0F, 22, 2.5, false, 3.0, new ChangeStrike(7.0F, 2.5)),
            "boar_spear",
            new TrickSounds(SOUND, SOUND, Optional.empty()),
            Optional.empty(),
            braced
                ? Optional.of(new TrickBrace(0.6, 0.9, 90.0F, 2.5, 10, 6.0F, 40, 80, SOUND))
                : Optional.empty());
    final List<String> keys =
        TrickTooltip.lines(spear, TrickForm.LONG).stream().map(TrickTooltipTest::key).toList();
    assertEquals(
        braced ? 1 : 0, keys.stream().filter("tooltip.nightborn.trick.brace"::equals).count());
    if (braced) {
      assertEquals(
          "tooltip.nightborn.trick.change_strike",
          keys.get(keys.indexOf("tooltip.nightborn.trick.brace") + 1));
      assertEquals(
          "tooltip.nightborn.trick.long",
          keys.get(keys.indexOf("tooltip.nightborn.trick.brace") - 4));
    }
  }
}
