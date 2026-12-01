package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RigArmorLayerTest {

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"vampire_male", "vampire_female", "player_wide", "player_slim"})
  @DisplayName("every rig that wears clothing has an anchor bone for each armour piece")
  void everyRigHasEveryAnchor(final String rig) throws IOException {
    final Set<String> bones = GeoAssets.boneNames(GeoAssets.ENTITY_GEO.resolve(rig + ".geo.json"));
    final Set<String> wholePieces =
        RigArmorLayer.PIECES.entrySet().stream()
            .filter(piece -> piece.getValue().carriesModel())
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet());
    assertTrue(bones.containsAll(wholePieces), rig + " has " + bones);
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"player_wide", "player_slim"})
  @DisplayName("a rig whose legs bend has an anchor below each knee for the leggings")
  void bendingRigsAnchorBothHalves(final String rig) throws IOException {
    final Set<String> bones = GeoAssets.boneNames(GeoAssets.ENTITY_GEO.resolve(rig + ".geo.json"));
    assertTrue(bones.containsAll(RigArmorLayer.PIECES.keySet()), rig + " has " + bones);
  }

  @ParameterizedTest(name = "{0}: below the joint {1}, carries a whole model {2}")
  @CsvSource({
    "armor_right_leg, false, true",
    "armor_right_shin, true, false",
    "armor_left_boot, true, true",
    "armor_body, false, true"
  })
  @DisplayName("leggings hang from the hip, boots from the knee, and a shin is the leggings again")
  void pieces(final String anchor, final boolean below, final boolean carries) {
    assertEquals(below, RigArmorLayer.PIECES.get(anchor).belowTheJoint());
    assertEquals(carries, RigArmorLayer.PIECES.get(anchor).carriesModel());
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "armor_head, true",
    "armor_left_boot, true",
    "right_arm, false",
    "right_arm_cut_end, false"
  })
  @DisplayName("only armour anchor bones count as anchors")
  void anchors(final String bone, final boolean anchor) {
    assertEquals(anchor, RigArmorLayer.anchor(bone));
  }
}
