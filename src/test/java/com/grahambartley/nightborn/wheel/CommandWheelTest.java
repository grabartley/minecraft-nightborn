package com.grahambartley.nightborn.wheel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.skill.SkillTree;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CommandWheelTest {

  @ParameterizedTest(name = "{0} then {1} -> shared {2}")
  @CsvSource({"VAMPIRE, VAMPIRE, true", "VAMPIRE, HUNTER, false", "HUNTER, HUNTER, true"})
  @DisplayName("features adding actions to the same kind of target share one wheel")
  void sharesASubject(final SkillTree first, final SkillTree second, final boolean shared) {
    assertEquals(
        shared,
        CommandWheel.subject(ArmorStandEntity.class, first)
            == CommandWheel.subject(ArmorStandEntity.class, second));
  }

  @ParameterizedTest(name = "{0} -> opens bare-handed {1}")
  @CsvSource({
    "net.minecraft.entity.decoration.ItemFrameEntity, true",
    "net.minecraft.entity.decoration.GlowItemFrameEntity, true",
    "net.minecraft.entity.decoration.InteractionEntity, false"
  })
  @DisplayName("the bare-hand listener serves only declared types, however often declared")
  void opensBareHanded(final Class<?> target, final boolean opens) {
    CommandWheel.bareHand(ItemFrameEntity.class);
    CommandWheel.bareHand(ItemFrameEntity.class);
    assertEquals(opens, CommandWheel.opensBareHanded(target));
  }
}
