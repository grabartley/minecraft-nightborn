package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class BatFormRendererTest {

  private static final Path CLIPS = GeoAssets.clips("vampire_bat");

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {
        "src/client/resources/assets/nightborn/geo/entity/vampire_bat.geo.json",
        "src/main/resources/assets/nightborn/textures/entity/vampire_bat.png",
        "src/main/resources/assets/nightborn/textures/entity/vampire_bat_glowmask.png"
      })
  @DisplayName("bat form draws the vampire bat's own rig, texture and glowing eyes")
  void sharesTheVampireBatArt(final String file) {
    assertTrue(Files.exists(Path.of(file)), file);
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(BatFormClip.class)
  @DisplayName("every clip bat form plays ships in the vampire bat's animations")
  void playsShippedClips(final BatFormClip clip) throws IOException {
    for (final String animation : clip.animations()) {
      assertTrue(GeoAssets.animations(CLIPS).has(animation), animation);
    }
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {BatLean.CLIP})
  @DisplayName("the lean bat form plays ships, angled by the lean variable")
  void shipsTheLean(final String clip) throws IOException {
    final String lean = GeoAssets.animations(CLIPS).getAsJsonObject(clip).toString();
    assertTrue(lean.contains(BatLean.VARIABLE), lean);
  }
}
