package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunTooltipTest {

  @ParameterizedTest(name = "{0} shots since cleaning: {1}")
  @CsvSource({"0, clean", "10, clean", "11, fouled", "18, fouled", "19, choked", "40, choked"})
  @DisplayName("the tooltip says how fouled the bore is")
  void fouling(final int wear, final String stage) {
    final GunStats stats =
        GunStats.DEFAULTS.with(GunStat.CLEAN_SHOTS, 10).with(GunStat.FOULED_SHOTS, 8);
    final TranslatableTextContent line =
        (TranslatableTextContent) GunTooltip.fouling(wear, stats).getContent();
    assertEquals(GunTooltip.KEY + stage, line.getKey());
  }
}
