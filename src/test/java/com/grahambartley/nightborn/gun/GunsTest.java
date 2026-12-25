package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsTest {

  @ParameterizedTest(name = "{0} pellets: {1}")
  @CsvSource({"1, false", "2, true", "10, true"})
  @DisplayName("a gun scatters when one shot throws more than one pellet")
  void scatters(final int pellets, final boolean scatters) {
    assertEquals(scatters, Guns.scatters(GunStats.DEFAULTS.with(GunStat.PELLETS, pellets)));
  }

  @ParameterizedTest(name = "{0} shots a powder, round {1}: {2} left")
  @CsvSource({"20, true, 19", "20, false, 20", "10, true, 9"})
  @DisplayName("a gun handed out loaded has spent one shot of powder on the round in it")
  void loaded(final int chargeShots, final boolean hasRound, final int charge) {
    final ItemStack round = hasRound ? new ItemStack(GunItems.IRON_BALL) : ItemStack.EMPTY;
    final GunContents contents =
        Guns.loaded(GunStats.DEFAULTS.with(GunStat.CHARGE_SHOTS, chargeShots), round);
    assertEquals(charge, contents.charge());
    assertEquals(0, contents.wear());
    assertEquals(hasRound, contents.chamber().isOf(GunItems.IRON_BALL));
  }
}
