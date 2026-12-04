package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GuildMasterEntityTest {

  static Stream<Arguments> attributes() {
    return Stream.of(
        Arguments.of(EntityAttributes.GENERIC_MAX_HEALTH, 30.0),
        Arguments.of(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.5),
        Arguments.of(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0),
        Arguments.of(EntityAttributes.GENERIC_ARMOR, 4.0),
        Arguments.of(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0),
        Arguments.of(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, 3.0));
  }

  @ParameterizedTest(name = "{0} = {1}")
  @MethodSource("attributes")
  @DisplayName("a Guild Master starts with its body and a player's reach")
  void startsWith(final RegistryEntry<EntityAttribute> attribute, final double value) {
    final DefaultAttributeContainer container =
        GuildMasterEntity.createGuildMasterAttributes().build();
    assertEquals(value, container.getBaseValue(attribute), 0.0001);
  }
}
