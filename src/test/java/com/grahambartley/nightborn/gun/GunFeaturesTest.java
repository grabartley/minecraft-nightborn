package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.gear.ShotEvents;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.raid.HouseNoise;
import com.grahambartley.nightborn.raid.NoiseAct;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunFeaturesTest {

  @ParameterizedTest(name = "{0} pellets: {1}")
  @CsvSource({"1, SHOT", "10, MUSKETOON_SHOT"})
  @DisplayName("a shot makes the noise of its gun and is reported with it, whoever's gun it is")
  void makesNoise(final int pellets, final NoiseAct act) {
    final LivingEntity shooter = mock(LivingEntity.class);
    final List<Item> reported = new ArrayList<>();
    ShotEvents.SHOT.register(
        (by, weapon) -> {
          if (by == shooter) {
            reported.add(weapon);
          }
        });
    try (MockedStatic<HouseNoise> noises = mockStatic(HouseNoise.class)) {
      GunEvents.FIRED
          .invoker()
          .fired(
              new GunEvents.Shot(
                  shooter,
                  Hand.MAIN_HAND,
                  new ItemStack(Items.STICK),
                  ItemStack.EMPTY,
                  null,
                  48.0,
                  false,
                  GunStats.DEFAULTS.with(GunStat.PELLETS, pellets)));
      noises.verify(() -> HouseNoise.make(shooter, act));
    }
    assertEquals(List.of(Items.STICK), reported);
  }

  @ParameterizedTest(
      name =
          "knocked {0}, vampire {1}, on the ground {2}, pouncing {3}, bat {4}, winged {5},"
              + " levitating {6}: grounded {7}")
  @CsvSource({
    "true, true, false, false, false, false, false, true",
    "true, true, true, true, false, false, false, true",
    "true, true, true, false, true, false, false, true",
    "true, true, true, false, false, true, false, true",
    "true, true, true, false, false, false, true, true",
    "true, true, true, false, false, false, false, false",
    "false, true, false, false, false, false, false, false",
    "true, false, false, false, false, false, false, false"
  })
  @DisplayName("a blow that knocks a vampire back brings it down from any kind of flight")
  void grounds(
      final boolean knocked,
      final boolean vampire,
      final boolean onGround,
      final boolean pouncing,
      final boolean bat,
      final boolean winged,
      final boolean levitating,
      final boolean grounded) {
    final LivingEntity target = mock(LivingEntity.class);
    when(target.isOnGround()).thenReturn(onGround);
    final GunEvents.Hit hit =
        new GunEvents.Hit(
            mock(LivingEntity.class),
            target,
            target,
            Vec3d.ZERO,
            ItemStack.EMPTY,
            ItemStack.EMPTY,
            4,
            knocked,
            0.0);
    try (MockedStatic<Vampires> vampires = mockStatic(Vampires.class);
        MockedStatic<Pounces> pounces = mockStatic(Pounces.class);
        MockedStatic<BatForm> bats = mockStatic(BatForm.class);
        MockedStatic<WingedForm> wings = mockStatic(WingedForm.class);
        MockedStatic<Levitation> levitations = mockStatic(Levitation.class);
        MockedStatic<Grounding> groundings = mockStatic(Grounding.class)) {
      vampires.when(() -> Vampires.isVampire(target)).thenReturn(vampire);
      pounces.when(() -> Pounces.pouncing(target)).thenReturn(pouncing);
      bats.when(() -> BatForm.isBat(target)).thenReturn(bat);
      wings.when(() -> WingedForm.on(target)).thenReturn(winged);
      levitations.when(() -> Levitation.isLevitating(target)).thenReturn(levitating);
      assertEquals(7.0, GunEvents.HIT.invoker().damage(hit, 7.0));
      groundings.verify(() -> Grounding.start(any(), anyInt()), times(grounded ? 1 : 0));
      pounces.verify(() -> Pounces.stop(target), times(grounded ? 1 : 0));
    }
  }
}
