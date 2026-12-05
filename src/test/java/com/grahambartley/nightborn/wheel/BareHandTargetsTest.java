package com.grahambartley.nightborn.wheel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BareHandTargetsTest {

  static Stream<Arguments> serves() {
    return Stream.of(
        Arguments.of(List.of(), ArmorStandEntity.class, false),
        Arguments.of(List.of(ArmorStandEntity.class), ArmorStandEntity.class, true),
        Arguments.of(List.of(ArmorStandEntity.class), CowEntity.class, false),
        Arguments.of(List.of(LivingEntity.class), ZombieEntity.class, true),
        Arguments.of(List.of(ZombieEntity.class), LivingEntity.class, false),
        Arguments.of(List.of(CowEntity.class, ZombieEntity.class), ZombieEntity.class, true));
  }

  @ParameterizedTest(name = "declared {0}, target {1} -> {2}")
  @MethodSource
  @DisplayName("only a declared type or one of its kinds opens bare-handed")
  void serves(
      final List<Class<? extends Entity>> declared,
      final Class<? extends Entity> target,
      final boolean expected) {
    final BareHandTargets targets = new BareHandTargets();
    declared.forEach(targets::declare);
    assertEquals(expected, targets.serves(target));
  }

  static Stream<Arguments> declared() {
    return Stream.of(
        Arguments.of(List.of(ArmorStandEntity.class), Set.of(ArmorStandEntity.class)),
        Arguments.of(
            List.of(ArmorStandEntity.class, ArmorStandEntity.class),
            Set.of(ArmorStandEntity.class)),
        Arguments.of(
            List.of(ArmorStandEntity.class, CowEntity.class, ArmorStandEntity.class),
            Set.of(ArmorStandEntity.class, CowEntity.class)));
  }

  @ParameterizedTest(name = "declaring {0} keeps {1}")
  @MethodSource
  @DisplayName("a type declared twice is kept once")
  void declared(final List<Class<? extends Entity>> declarations, final Set<Class<?>> expected) {
    final BareHandTargets targets = new BareHandTargets();
    declarations.forEach(targets::declare);
    assertEquals(expected, targets.declared());
  }
}
