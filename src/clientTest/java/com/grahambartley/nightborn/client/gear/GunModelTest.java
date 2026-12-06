package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GunModelTest {

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"wheellock_pistol", "musketoon"})
  @DisplayName("each gun draws its own geometry, lock clips and texture")
  void resources(final String name) {
    final GunModel model = new GunModel(name);
    assertEquals(
        Identifier.of("nightborn", "geo/item/" + name + ".geo.json"), model.getModelResource(null));
    assertEquals(
        Identifier.of("nightborn", "animations/item/" + name + ".animation.json"),
        model.getAnimationResource(null));
    assertEquals(
        Identifier.of("nightborn", "textures/entity/" + name + ".png"),
        model.getTextureResource(null));
  }
}
