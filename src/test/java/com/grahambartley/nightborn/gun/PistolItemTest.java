package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.config.NightbornConfig;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PistolItemTest {

  static Stream<Arguments> repairs() {
    return Stream.of(
        Arguments.of(Items.IRON_INGOT, true),
        Arguments.of(Items.IRON_NUGGET, false),
        Arguments.of(Items.GOLD_INGOT, false));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("repairs")
  @DisplayName("a pistol is mended with iron ingots")
  void repairs(final Item ingredient, final boolean repairs) {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    assertEquals(repairs, GunItems.WHEELLOCK_PISTOL.canRepair(gun, new ItemStack(ingredient)));
  }

  @Test
  @DisplayName("the pistol's profile reads the pistol settings, its rounds and its clips")
  void profile() {
    final NightbornConfig config =
        NightbornConfig.DEFAULTS
            .with(GunSettings.PISTOL_DAMAGE, 11)
            .with(GunSettings.PISTOL_RELOAD_TICKS, 170)
            .with(GunSettings.GUN_CLEAN_SHOTS, 12);
    assertEquals(
        new GunProfile(
            11,
            16,
            32,
            40,
            170,
            20,
            1,
            6,
            10,
            20,
            new Fouling(12, 8, 6),
            GunTags.PISTOL_ROUNDS,
            "pistol",
            PistolItem.SOUNDS,
            PistolItem.REPORT),
        ((PistolItem) GunItems.WHEELLOCK_PISTOL).profile(config));
    assertEquals(200, PistolItem.DURABILITY);
  }
}
