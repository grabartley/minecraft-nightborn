package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.gun.GunItems;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BeltGunSupplyTest {

  private static final Predicate<ItemStack> BALLS =
      stack -> stack.isOf(GunItems.IRON_BALL) || stack.isOf(GunItems.SILVER_BALL);

  private static KitBelt belt(final int rounds) {
    final KitBelt belt = new KitBelt();
    belt.fill(
        new HunterKit(
            Optional.empty(),
            Identifier.of("nightborn", "silver_sword"),
            Optional.empty(),
            Optional.empty(),
            0,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.of(
                new KitGun(
                    Identifier.of("nightborn", "wheellock_pistol"),
                    1.0F,
                    rounds,
                    Identifier.of("nightborn", "iron_ball"),
                    Optional.empty())),
            0,
            0.0,
            0.0),
        0.0F);
    return belt;
  }

  @ParameterizedTest(name = "{0} rounds of {1}, {2} taken: {3} given, {4} left")
  @CsvSource({
    "6, nightborn:iron_ball, 1, 1, 5",
    "6, nightborn:silver_ball, 6, 6, 0",
    "2, nightborn:iron_ball, 5, 2, 0",
    "6, minecraft:stick, 3, 0, 6",
    "6, nightborn:no_such_ball, 1, 0, 6"
  })
  @DisplayName(
      "a hunter loads only its own round, one from the belt each time, until none are left")
  void takesOneRoundAtATime(
      final int rounds, final String round, final int tries, final int given, final int left) {
    final KitBelt belt = belt(rounds);
    final BeltGunSupply supply = new BeltGunSupply(belt, Optional.of(Identifier.of(round)));
    int took = 0;
    for (int i = 0; i < tries; i++) {
      final Optional<ItemStack> taken = supply.take(BALLS);
      took += taken.map(ItemStack::getCount).orElse(0);
      taken.ifPresent(
          stack ->
              assertEquals(
                  Identifier.of(round),
                  stack.getRegistryEntry().getKey().orElseThrow().getValue()));
    }
    assertEquals(given, took);
    assertEquals(left, belt.rounds());
    assertEquals(left > 0 && given > 0, supply.has(BALLS));
  }

  @ParameterizedTest(name = "{0} rounds")
  @CsvSource({"1", "6"})
  @DisplayName("a hunter carries no loose gunpowder: its gun starts full")
  void noLoosePowder(final int rounds) {
    final Predicate<ItemStack> powder = stack -> stack.isOf(Items.GUNPOWDER);
    final KitBelt belt = belt(rounds);
    final BeltGunSupply supply =
        new BeltGunSupply(belt, Optional.of(Identifier.of("nightborn", "iron_ball")));
    assertFalse(supply.has(powder));
    assertEquals(Optional.empty(), supply.take(powder));
    assertEquals(rounds, belt.rounds());
  }
}
