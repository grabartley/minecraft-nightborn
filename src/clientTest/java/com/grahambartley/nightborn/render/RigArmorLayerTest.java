package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.EquipmentSlot;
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
        RigArmorLayer.PIECES.keySet().stream()
            .filter(anchor -> !anchor.endsWith("_shin"))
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

  @ParameterizedTest(name = "{0} hangs {1} {2}")
  @CsvSource({
    "armor_body, CHEST, WHOLE",
    "armor_right_leg, LEGS, WHOLE",
    "armor_right_leg, FEET, CUFF",
    "armor_left_shin, LEGS, BELOW",
    "armor_left_boot, FEET, BELOW"
  })
  @DisplayName("leggings hang from hip and knee, boots from the knee with their cuff on the thigh")
  void pieces(final String anchor, final EquipmentSlot slot, final RigArmorLayer.Hang hang) {
    final RigArmorLayer.Piece piece =
        RigArmorLayer.PIECES.get(anchor).stream()
            .filter(worn -> worn.slot() == slot)
            .findFirst()
            .orElseThrow();
    assertEquals(hang, piece.hang());
    assertEquals(hang == RigArmorLayer.Hang.BELOW, piece.belowTheJoint());
  }

  @ParameterizedTest(name = "{0} piece, {1} item, {2} span -> worn {3}")
  @CsvSource({
    "WHOLE, NONE, WHOLE, false",
    "WHOLE, VANILLA, UPPER, true",
    "WHOLE, GECKO, WHOLE, true",
    "BELOW, VANILLA, LOWER, true",
    "BELOW, GECKO, LOWER, true",
    "BELOW, NONE, LOWER, false",
    "CUFF, GECKO, UPPER, true",
    "CUFF, GECKO, WHOLE, false",
    "CUFF, VANILLA, UPPER, false",
    "CUFF, NONE, UPPER, false"
  })
  @DisplayName("a cuff is only the top of a modelled boot on a leg that bends")
  void worn(
      final RigArmorLayer.Hang hang,
      final ArmorDraw draw,
      final RigArmorSpan span,
      final boolean worn) {
    assertEquals(
        worn, new RigArmorLayer.Piece(EquipmentSlot.FEET, "right_leg", hang).worn(draw, span));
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
