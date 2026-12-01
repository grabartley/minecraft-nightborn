package com.grahambartley.nightborn.mob.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BodyNeedTest {

  static BodyState missing(final String parts) {
    BodyState body = BodyState.WHOLE;
    if (!parts.isEmpty()) {
      for (final String name : parts.split(";")) {
        body = body.cut(BodyPart.valueOf(name), 0L, 0);
      }
    }
    return body;
  }

  @ParameterizedTest(name = "{0} with [{1}] missing: {2}")
  @CsvSource({
    "ARM, '', true",
    "ARM, RIGHT_ARM, true",
    "ARM, LEFT_ARM, true",
    "ARM, RIGHT_ARM;LEFT_ARM, false",
    "ARM, RIGHT_LEG;HEAD, true",
    "ARMS, '', true",
    "ARMS, RIGHT_ARM, false",
    "ARMS, LEFT_ARM, false",
    "ARMS, LEFT_LEG, true",
    "LEGS, '', true",
    "LEGS, RIGHT_LEG, false",
    "LEGS, LEFT_LEG, false",
    "LEGS, RIGHT_ARM;LEFT_ARM, true",
    "HEAD, '', true",
    "HEAD, HEAD, false",
    "HEAD, RIGHT_ARM;LEFT_ARM;RIGHT_LEG;LEFT_LEG, true"
  })
  @DisplayName("a need is met only while the body still has the parts it names")
  void met(final BodyNeed need, final String parts, final boolean met) {
    assertEquals(met, need.met(missing(parts)));
  }

  @ParameterizedTest(name = "needs [{0}] with [{1}] missing: {2}")
  @CsvSource({
    "'', RIGHT_ARM;LEFT_ARM;RIGHT_LEG;LEFT_LEG;HEAD, true",
    "arm;legs, '', true",
    "arm;legs, RIGHT_ARM, true",
    "arm;legs, LEFT_LEG, false",
    "arms, LEFT_ARM, false",
    "wings, '', false"
  })
  @DisplayName("a use's needs are all met, and a need with no known name is never met")
  void allMet(final String needs, final String parts, final boolean met) {
    assertEquals(
        met,
        BodyNeed.allMet(needs.isEmpty() ? List.of() : List.of(needs.split(";")), missing(parts)));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(BodyNeed.class)
  @DisplayName("each need is found by its data name")
  void byKey(final BodyNeed need) {
    assertEquals(Optional.of(need), BodyNeed.byKey(need.key()));
  }
}
