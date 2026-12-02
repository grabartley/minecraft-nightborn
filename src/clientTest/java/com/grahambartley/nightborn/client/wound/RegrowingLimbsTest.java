package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RegrowingLimbsTest {

  private static Set<BodyPart> parts(final String names) {
    return names.isBlank()
        ? EnumSet.noneOf(BodyPart.class)
        : Arrays.stream(names.split(" "))
            .map(BodyPart::valueOf)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(BodyPart.class)));
  }

  @ParameterizedTest(name = "closed [{0}], bone [{1}], flesh [{2}], wrapped [{3}]")
  @CsvSource({
    "'', '', '', '', '', ''",
    "HEAD LEFT_ARM, '', '', '', '', ''",
    "'', RIGHT_ARM, '', '', RIGHT_ARM, ''",
    "'', '', LEFT_LEG, '', LEFT_LEG, LEFT_LEG",
    "RIGHT_LEG, HEAD, LEFT_ARM, '', HEAD LEFT_ARM, LEFT_ARM",
    "'', '', '', HEAD RIGHT_ARM, '', ''"
  })
  @DisplayName(
      "bare bone is drawn for a part in the bone or flesh stage, flesh over it only in the flesh"
          + " stage, and nothing for a closed or wrapped wound")
  void passes(
      final String closed,
      final String bone,
      final String flesh,
      final String wrapped,
      final String boneDrawn,
      final String fleshDrawn) {
    final Map<WoundLook, Set<BodyPart>> looks = new EnumMap<>(WoundLook.class);
    Map.of(
            WoundLook.CLOSED, closed,
            WoundLook.BONE, bone,
            WoundLook.FLESH, flesh,
            WoundLook.WRAPPED, wrapped)
        .forEach(
            (look, names) -> {
              if (!names.isBlank()) {
                looks.put(look, parts(names));
              }
            });
    final List<LimbPass> expected =
        java.util.stream.Stream.of(
                LimbPass.of(LimbModel.REGROWING, parts(boneDrawn)),
                new LimbPass(LimbModel.REGROWING, RegrowingLimbs.FLESH_SUFFIX, parts(fleshDrawn)))
            .filter(pass -> !pass.parts().isEmpty())
            .toList();
    assertEquals(expected, RegrowingLimbs.passes(looks));
  }
}
