package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.gear.SilverMaterial;
import java.util.stream.Stream;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickMaterialTest {

  static Stream<Arguments> materials() {
    return Stream.of(
        Arguments.of(ToolMaterials.IRON, 250),
        Arguments.of(SilverMaterial.SILVER, 180),
        Arguments.of(SilverMaterial.SILVER, 500));
  }

  @ParameterizedTest(name = "{0} at {1}")
  @MethodSource("materials")
  @DisplayName("a grade wears at its own rate and is otherwise its metal")
  void wraps(final ToolMaterial base, final int durability) {
    final TrickMaterial material = new TrickMaterial(base, durability);
    assertEquals(durability, material.getDurability());
    assertEquals(base.getAttackDamage(), material.getAttackDamage());
    assertEquals(base.getMiningSpeedMultiplier(), material.getMiningSpeedMultiplier());
    assertEquals(base.getEnchantability(), material.getEnchantability());
    assertEquals(base.getInverseTag(), material.getInverseTag());
  }
}
