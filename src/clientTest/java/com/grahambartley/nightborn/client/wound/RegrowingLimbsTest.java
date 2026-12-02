package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RegrowingLimbsTest {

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
                looks.put(look, BodyParts.parse(names));
              }
            });
    final List<LimbPass> expected = new ArrayList<>();
    if (!boneDrawn.isBlank()) {
      expected.add(LimbPass.of(LimbModel.REGROWING, BodyParts.parse(boneDrawn)));
    }
    if (!fleshDrawn.isBlank()) {
      expected.add(new LimbPass(LimbModel.REGROWING, "_flesh", BodyParts.parse(fleshDrawn)));
    }
    assertEquals(expected, RegrowingLimbs.passes(looks));
  }
}
