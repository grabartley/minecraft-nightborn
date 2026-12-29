package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.faction.Allies;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

@ExtendWith(MinecraftBootstrapExtension.class)
class MusketoonAimTest {

  @ParameterizedTest(name = "ally {5}, alive {6}, at ({0}, {1}, {2}) of radius {3}: clear {4}")
  @CsvSource({
    "0, 0, 5, 0.3, false, true, true",
    "1, 0, 5, 0.3, false, true, true",
    "3, 0, 5, 0.3, true, true, true",
    "1.3, 0, 8, 0.3, false, true, true",
    "0, 0, 9, 0.3, true, true, true",
    "0, 0, 8.2, 0.3, false, true, true",
    "0, 0, -3, 0.3, true, true, true",
    "0.2, 0, 0.1, 0.3, false, true, true",
    "0, 0, 5, 0.3, true, false, true",
    "0, 0, 5, 0.3, true, true, false"
  })
  @DisplayName("a hunter holds fire while a living ally's body touches its cone within reach")
  void clear(
      final double x,
      final double y,
      final double z,
      final double radius,
      final boolean clear,
      final boolean allied,
      final boolean alive) {
    final World world = mock(World.class);
    final HunterEntity hunter = mock(HunterEntity.class);
    final ItemStack gun = ItemStack.EMPTY;
    final KitBelt belt = mock(KitBelt.class);
    when(hunter.getWorld()).thenReturn(world);
    when(hunter.getEyePos()).thenReturn(Vec3d.ZERO);
    when(hunter.belt()).thenReturn(belt);
    when(belt.gun()).thenReturn(gun);
    final LivingEntity target = body(new Vec3d(0.0, 0.0, 6.0), 0.3, true);
    final LivingEntity other = body(new Vec3d(x, y, z), radius, alive);
    when(world.getEntitiesByClass(eq(LivingEntity.class), any(Box.class), any()))
        .thenAnswer(
            call -> {
              final Predicate<LivingEntity> wanted = call.getArgument(2);
              return Stream.of(hunter, target, other).filter(wanted).toList();
            });
    final GunInfo info = mock(GunInfo.class);
    when(info.stats()).thenReturn(GunStats.DEFAULTS.with(GunStat.CONE, 14.0));
    try (MockedStatic<GunInfo> infos = mockStatic(GunInfo.class);
        MockedStatic<ServerConfigService> configs = mockStatic(ServerConfigService.class);
        MockedStatic<Allies> allies = mockStatic(Allies.class)) {
      infos.when(() -> GunInfo.held(hunter, Hand.OFF_HAND, gun)).thenReturn(Optional.of(info));
      configs.when(ServerConfigService::current).thenReturn(NightbornConfig.DEFAULTS);
      for (final LivingEntity seen : List.of(hunter, target)) {
        allies.when(() -> Allies.allied(hunter, seen)).thenReturn(true);
      }
      allies.when(() -> Allies.allied(hunter, other)).thenReturn(allied);
      assertEquals(clear, MusketoonAim.clear(hunter, target));
    }
  }

  private static LivingEntity body(final Vec3d centre, final double radius, final boolean alive) {
    final LivingEntity body = mock(LivingEntity.class);
    when(body.isAlive()).thenReturn(alive);
    when(body.getBoundingBox())
        .thenReturn(Box.of(centre, radius * 2.0, radius * 2.0, radius * 2.0));
    when(body.getWidth()).thenReturn((float) (radius * 2.0));
    return body;
  }
}
