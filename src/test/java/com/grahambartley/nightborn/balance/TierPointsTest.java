package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.rank.RankNeeds;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TierPointsTest {

  @ParameterizedTest(name = "tier {0} holds {1} vampire points and {2} hunter points")
  @CsvSource({"0, 6, 0", "1, 16, 10", "2, 30, 45", "3, 48, 100", "9, 48, 0", "-1, 6, 0"})
  void points(final int tier, final int vampire, final int hunter) {
    assertEquals(vampire, TierPoints.vampire(tier));
    assertEquals(hunter, TierPoints.hunter(new RankNeeds(List.of(10, 45, 100)), tier));
  }
}
