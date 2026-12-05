package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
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

  @ParameterizedTest(name = "carries a stake {0}, stands off {1}")
  @CsvSource({"true, false", "false, true", "true, true", "false, false"})
  @DisplayName("a Guild Master's kit and stake calls go to the kit it carries and to its tactics")
  void wieldsItsKit(final boolean stake, final boolean shoots) {
    final GuildMasterEntity master = mock(GuildMasterEntity.class, CALLS_REAL_METHODS);
    final CarriedKit carried = new CarriedKit(Random.create(0L));
    final HunterTactics<?> tactics = mock(HunterTactics.class);
    doReturn(carried).when(master).carried();
    doReturn(tactics).when(master).tactics();
    when(tactics.carriesStake()).thenReturn(stake);
    when(tactics.shoots()).thenReturn(shoots);
    assertSame(carried.belt(), master.belt());
    assertNull(master.carriedKit());
    assertEquals(stake, master.carriesStake());
    assertEquals(shoots, master.standsOff());
    master.drawStake();
    master.shootAt(null, 1.0F);
    verify(tactics).drawStake();
    verify(tactics).shoot();
  }
}
