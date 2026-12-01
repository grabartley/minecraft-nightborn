package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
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
    final List<ModelPart.Cuboid> cuboids = new ArrayList<>();
    part.forEachCuboid(new MatrixStack(), (matrix, path, index, cuboid) -> cuboids.add(cuboid));
    final ModelPart.Cuboid first = cuboids.getFirst();
    assertEquals(0.0F, first.minY, 1.0E-4F);
    assertEquals(6.0F, first.maxY, 1.0E-4F);
    assertEquals(4.0F, first.maxX - first.minX, 1.0E-4F);
    assertEquals(4.0F, first.maxZ - first.minZ, 1.0E-4F);
    assertEquals(span == RigArmorSpan.LOWER ? 2 : 1, cuboids.size());
    assertEquals(6.0F, cuboids.getLast().maxY, 1.0E-4F);
  }

  private static ModelPart empty() {
    return net.minecraft.client.render.entity.model.BipedEntityModel.getModelData(
            net.minecraft.client.model.Dilation.NONE, 0.0F)
        .getRoot()
        .createPart(64, 32);
  }

  @ParameterizedTest(name = "{0} {1} {2}")
  @CsvSource({"LEGS, right_leg, UPPER", "FEET, left_leg, LOWER"})
  @DisplayName("a half is cut once and handed back each frame")
  void halfIsKept(final EquipmentSlot slot, final String leg, final RigArmorSpan span) {
    final RigArmorModels models = new RigArmorModels(empty(), empty());
    assertSame(models.half(slot, leg, span), models.half(slot, leg, span));
  }

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({"LEGS, right_leg", "FEET, left_leg", "CHEST, body"})
  @DisplayName("a whole piece's box is read once")
  void wholeIsKept(final EquipmentSlot slot, final String name) {
    final RigArmorModels models = new RigArmorModels(empty(), empty());
    final ModelPart part = models.part(slot, name);
    assertSame(models.whole(part), models.whole(part));
  }
}
