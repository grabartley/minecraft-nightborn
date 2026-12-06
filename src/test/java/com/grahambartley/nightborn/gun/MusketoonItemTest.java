package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.config.MusketoonSettings;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.raid.NoiseAct;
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
class MusketoonItemTest {

  static Stream<Arguments> repairs() {
    return Stream.of(
        Arguments.of(Items.IRON_INGOT, true),
        Arguments.of(Items.IRON_NUGGET, false),
        Arguments.of(Items.COPPER_INGOT, false));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("repairs")
  @DisplayName("a musketoon is mended with iron ingots")
  void repairs(final Item ingredient, final boolean repairs) {
    final ItemStack gun = new ItemStack(GunItems.MUSKETOON);
    assertEquals(repairs, GunItems.MUSKETOON.canRepair(gun, new ItemStack(ingredient)));
  }

  static Stream<Arguments> otherHands() {
    return Stream.of(
        Arguments.of(ItemStack.EMPTY, false),
        Arguments.of(new ItemStack(Items.TORCH), true),
        Arguments.of(new ItemStack(GunItems.CLEANING_KIT), true));
  }

  @ParameterizedTest(name = "{0}: crowded {1}")
  @MethodSource("otherHands")
  @DisplayName("anything at all in the other hand crowds the shot")
  void crowded(final ItemStack otherHand, final boolean crowded) {
    assertEquals(crowded, MusketoonItem.crowded(otherHand));
  }

  @Test
  @DisplayName("the musketoon's profile reads its own settings, shot, louder report and clips")
  void profile() {
    final NightbornConfig config =
        NightbornConfig.DEFAULTS
            .with(MusketoonSettings.PELLET_DAMAGE, 3)
            .with(MusketoonSettings.SHOTS_PER_POWDER, 12)
            .with(MusketoonSettings.RELOAD_TICKS, 200)
            .with(MusketoonSettings.FOULED_SHOTS, 5);
    final GunProfile profile = ((MusketoonItem) GunItems.MUSKETOON).profile(config);
    assertEquals(3, profile.damage());
    assertEquals(4, profile.trueBlocks());
    assertEquals(12, profile.spentBlocks());
    assertEquals(0, profile.staggerTicks());
    assertEquals(200, profile.reloadTicks());
    assertEquals(12, profile.shotsPerPowder());
    assertEquals(new Fouling(6, 5, 6), profile.fouling());
    assertEquals(GunTags.MUSKETOON_ROUNDS, profile.rounds());
    assertEquals(MusketoonItem.SOUNDS, profile.sounds());
    assertEquals(NoiseAct.MUSKETOON_SHOT, profile.report().noise());
    assertEquals(160, MusketoonItem.DURABILITY);
    assertEquals(160, new ItemStack(GunItems.MUSKETOON).getMaxDamage());
  }

  @Test
  @DisplayName("the musketoon throws more smoke and a wider flash than the pistol")
  void louderThanThePistol() {
    final GunReport musketoon = MusketoonItem.REPORT;
    final GunReport pistol = PistolItem.REPORT;
    assertEquals(true, musketoon.smokePuffs() > pistol.smokePuffs());
    assertEquals(true, musketoon.flashSparks() > pistol.flashSparks());
    assertEquals(true, musketoon.flashWidth() > pistol.flashWidth());
  }
}
