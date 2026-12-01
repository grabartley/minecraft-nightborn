package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlayerRigModelTest {

  @ParameterizedTest(name = "slim {0}: {1}")
  @CsvSource({"true, geo/entity/player_slim.geo.json", "false, geo/entity/player_wide.geo.json"})
  @DisplayName("a slim or wide skin picks its own player rig, and that rig ships")
  void geo(final boolean slim, final String path) {
    assertEquals(path, PlayerRigModel.geo(slim).getPath());
    assertTrue(Files.exists(GeoAssets.file(PlayerRigModel.geo(slim))));
  }

  @ParameterizedTest(name = "slim {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a clip the vampire file lacks is looked for in the player's own file, which ships")
  void ownClips(final boolean slim) {
    final net.minecraft.util.Identifier[] fallbacks =
        new PlayerRigModel(slim).getAnimationResourceFallbacks(PlayerRigAnimatable.INSTANCE);
    assertEquals(1, fallbacks.length);
    assertEquals(PlayerRigModel.OWN_CLIPS, fallbacks[0]);
    assertTrue(
        Files.exists(
            java.nio.file.Path.of("src/client/resources/assets/nightborn")
                .resolve(PlayerRigModel.OWN_CLIPS.getPath())));
  }
}
