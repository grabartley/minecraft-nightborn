package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsTest {

  @ParameterizedTest(name = "{0} pellets: {1}")
  @CsvSource({"1, false", "2, true", "10, true"})
  @DisplayName("a gun scatters when one shot throws more than one pellet")
  void scatters(final int pellets, final boolean scatters) {
    withGun(pellets, (world, gun) -> assertEquals(scatters, Guns.scatters(world, gun)));
  }

  @ParameterizedTest(name = "{0} shots a powder, round {1}: {2} left")
  @CsvSource({"20, true, 19", "20, false, 20", "10, true, 9"})
  @DisplayName("a gun handed out loaded has spent one shot of powder on the round in it")
  void loaded(final int chargeShots, final boolean hasRound, final int charge) {
    final ItemStack round = hasRound ? new ItemStack(GunItems.IRON_BALL) : ItemStack.EMPTY;
    withGun(
        GunStats.DEFAULTS.with(GunStat.CHARGE_SHOTS, chargeShots),
        (world, gun) -> {
          Guns.load(world, gun, round);
          final GunContents contents = GunContents.of(gun);
          assertEquals(charge, contents.charge());
          assertEquals(0, contents.wear());
          assertEquals(hasRound, contents.chamber().isOf(GunItems.IRON_BALL));
        });
  }

  @ParameterizedTest(name = "{0} pellets, asked for {1}: {2}")
  @CsvSource({"1, 3.5, 3.5", "10, 3.5, 0"})
  @DisplayName("a gun that scatters needs no more spread than its own cone")
  void spread(final int pellets, final float asked, final float spread) {
    withGun(pellets, (world, gun) -> assertEquals(spread, Guns.spread(world, gun, asked)));
  }

  @ParameterizedTest(name = "{0} pellets, a gun's bullet {1}: ball {2}, scattered {3}")
  @CsvSource({
    "1, true, true, false",
    "10, true, false, true",
    "1, false, false, false",
    "10, false, false, false"
  })
  @DisplayName("a wound is told by the gun its bullet came from, with nobody left to have fired it")
  void wounds(
      final int pellets, final boolean bullet, final boolean ball, final boolean scattered) {
    withGun(
        pellets,
        (world, gun) -> {
          final Entity projectile = mock(Entity.class);
          final DamageSource source = mock(DamageSource.class);
          when(source.getSource()).thenReturn(projectile);
          when(source.getWeaponStack()).thenReturn(gun);
          try (MockedStatic<GunShooting> shooting = mockStatic(GunShooting.class)) {
            shooting
                .when(() -> GunShooting.round(projectile))
                .thenReturn(
                    bullet ? Optional.of(new ItemStack(GunItems.IRON_BALL)) : Optional.empty());
            assertEquals(bullet, Guns.shot(source));
            assertEquals(ball, Guns.singleBall(world, source));
            assertEquals(scattered, Guns.scattered(world, source));
          }
        });
  }

  private static void withGun(final int pellets, final BiConsumer<World, ItemStack> check) {
    withGun(GunStats.DEFAULTS.with(GunStat.PELLETS, pellets), check);
  }

  private static void withGun(final GunStats stats, final BiConsumer<World, ItemStack> check) {
    final World world = mock(World.class);
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    final GunInfo info = mock(GunInfo.class);
    when(info.stats()).thenReturn(stats);
    try (MockedStatic<GunInfo> infos = mockStatic(GunInfo.class)) {
      infos.when(() -> GunInfo.of(world, gun)).thenReturn(Optional.of(info));
      check.accept(world, gun);
    }
  }
}
