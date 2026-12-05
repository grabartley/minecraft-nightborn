package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickWeaponModelTest {

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "nightborn:saw_blade, nightborn:textures/entity/saw_blade.png",
    "nightborn:silver_saw_blade, nightborn:textures/entity/silver_saw_blade.png",
    "nightborn:ashen_silver_saw_blade, nightborn:textures/entity/ashen_silver_saw_blade.png"
  })
  @DisplayName("each grade draws the shared model with its own texture")
  void texture(final String item, final String texture) {
    assertEquals(Identifier.of(texture), TrickWeaponModel.texture(Identifier.of(item)));
  }
}
