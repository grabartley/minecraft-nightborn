package com.grahambartley.nightborn.mob.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.trick.ChangeStrike;
import com.grahambartley.nightborn.trick.FormStats;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickForms;
import com.grahambartley.nightborn.trick.TrickSounds;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickReachesTest {

  static final Identifier SOUND = Identifier.of("nightborn", "item.saw_blade.open");
  static final TrickForms SAW =
      new TrickForms(
          new FormStats(5.0F, 2.0F, 12, 0.0, false, 3.0, new ChangeStrike(6.0F, 0.0)),
          new FormStats(7.0F, 2.0F, 20, 1.5, true, 3.0, new ChangeStrike(8.0F, 1.5)),
          "saw_blade",
          new TrickSounds(SOUND, SOUND, Optional.empty()));

  @ParameterizedTest(name = "{0}, base {1}, distance {2}")
  @CsvSource({
    "SHORT, 3.0, 3.5, false, 1.0, 1.0",
    "SHORT, 3.0, 2.0, false, 0.0, 1.0",
    "LONG, 3.0, 5.0, true, 1.0, 0.0",
    "LONG, 3.0, 4.4, true, 1.0, 1.0"
  })
  @DisplayName("a hunter reads its form and where its foe stands against both reaches")
  void reads(
      final TrickForm form,
      final double base,
      final double distance,
      final boolean longForm,
      final double pastShort,
      final double inLong) {
    final TrickReach reach = TrickReaches.of(SAW, form, base, distance);
    assertEquals(longForm ? 1.0 : 0.0, reach.longFormFlag());
    assertEquals(pastShort, reach.pastShortReach());
    assertEquals(inLong, reach.inLongReach());
    assertEquals(base, reach.shortReach());
    assertEquals(base + 1.5, reach.longReach());
  }
}
