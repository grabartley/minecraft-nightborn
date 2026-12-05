package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickWeaponItemTest {

  static Stream<Arguments> grades() {
    return Stream.of(
        Arguments.of(TrickItems.SAW_BLADE, "saw_blade"),
        Arguments.of(TrickItems.SILVER_SAW_BLADE, "saw_blade"),
        Arguments.of(TrickItems.ASHEN_SILVER_SAW_BLADE, "saw_blade"));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("grades")
  @DisplayName("every grade of a trick weapon draws the one model its weapon shares")
  void model(final Item item, final String model) {
    assertEquals(model, ((TrickWeaponItem) item).model());
  }
}
