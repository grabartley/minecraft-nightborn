package com.grahambartley.nightborn.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CenserFlailItemTest {

  @ParameterizedTest(name = "{0} of {1}: {2}")
  @CsvSource({
    "60, 60, tooltip.nightborn.censer_flail.incense",
    "1, 60, tooltip.nightborn.censer_flail.incense",
    "0, 60, tooltip.nightborn.censer_flail.empty",
    "0, 0, tooltip.nightborn.censer_flail.empty"
  })
  @DisplayName("the tooltip shows the swings left, or how to light an empty censer")
  void line(final int left, final int full, final String key) {
    final TranslatableTextContent content =
        (TranslatableTextContent) CenserFlailItem.line(new Incense(left, full)).getContent();
    assertEquals(key, content.getKey());
    if (left > 0) {
      assertEquals(left, content.getArgs()[0]);
      assertEquals(full, content.getArgs()[1]);
    }
  }
}
