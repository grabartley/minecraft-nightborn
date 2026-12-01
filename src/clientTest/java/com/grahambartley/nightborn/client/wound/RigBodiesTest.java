package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RigBodiesTest {

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
    "rig_body/vampire_male.json, geo/entity/vampire_male.geo.json",
    "rig_body/player_slim.json, geo/entity/player_slim.geo.json"
  })
  @DisplayName("a rig body file is matched to the rig of the same name")
  void matchesRig(final String file, final String geo) {
    final Identifier rig = RigBodies.geoFor(Identifier.of("nightborn", file));
    assertEquals(Identifier.of("nightborn", geo), rig);
    assertTrue(Files.exists(BakedRigs.ENTITY_GEO.getParent().getParent().resolve(geo)));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"nightborn:geo/entity/vampire_bat.geo.json", "nightborn:geo/entity/missing.geo.json"})
  @DisplayName("a rig with no body file has no parts to lose")
  void unknownRig(final String geo) {
    assertEquals(RigBody.NONE, RigBodies.of(Identifier.of(geo)));
  }
}
