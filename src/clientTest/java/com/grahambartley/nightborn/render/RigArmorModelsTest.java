package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.client.model.ModelPart;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RigArmorModelsTest {

  @ParameterizedTest(name = "{0} {1} {2}")
  @CsvSource({
    "LEGS, right_leg, UPPER",
    "LEGS, left_leg, UPPER",
    "LEGS, right_leg, LOWER",
    "FEET, left_leg, LOWER"
  })
  @DisplayName("half a leg piece is half as tall as vanilla's leg, hung from its own joint")
  void half(final EquipmentSlot slot, final String leg, final RigArmorSpan span) {
    final ModelPart part = new RigArmorModels(empty(), empty()).half(slot, leg, span);
    final ModelPart.Cuboid first = part.getRandomCuboid(Random.create(0L));
    assertEquals(0.0F, first.minY, 1.0E-4F);
    assertEquals(6.0F, first.maxY, 1.0E-4F);
    assertEquals(4.0F, first.maxX - first.minX, 1.0E-4F);
    assertEquals(4.0F, first.maxZ - first.minZ, 1.0E-4F);
  }

  private static ModelPart empty() {
    return net.minecraft.client.render.entity.model.BipedEntityModel.getModelData(
            net.minecraft.client.model.Dilation.NONE, 0.0F)
        .getRoot()
        .createPart(64, 32);
  }
}
