package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.guild.HunterKit;
import com.grahambartley.nightborn.guild.KitGun;
import com.grahambartley.nightborn.gun.GunItems;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HandTagsTest {

  private static final Optional<Identifier> SILVER_CRUCIFIX =
      Optional.of(Identifier.of("nightborn", "silver_crucifix"));

  private static HunterKit kit(
      final String offHand, final boolean handCrossbow, final boolean crucifixInHand) {
    return new HunterKit(
        Optional.empty(),
        Identifier.of("nightborn", "silver_sword"),
        offHand.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(offHand)),
        Optional.empty(),
        0,
        Optional.empty(),
        crucifixInHand ? Optional.of(HunterKit.Carry.OFF_HAND) : Optional.of(HunterKit.Carry.BELT),
        handCrossbow ? Optional.of(HunterKit.Carry.OFF_HAND) : Optional.empty(),
        Optional.of(
            new KitGun(
                Identifier.of("nightborn", "wheellock_pistol"),
                0.3333F,
                6,
                Identifier.of("nightborn", "iron_ball"),
                Optional.empty())),
        0,
        0.0,
        0.0);
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "nightborn:wheellock_pistol, wheellock pistol",
    "nightborn:hand_crossbow, hand crossbow",
    "minecraft:iron_sword, iron sword",
    "nightborn:Silver_Sword, silver sword"
  })
  @DisplayName("an item is named by its id's path in plain words")
  void name(final String id, final String name) {
    assertEquals(name, HandTags.name(Identifier.of(id.toLowerCase(java.util.Locale.ROOT))));
  }

  @Test
  @DisplayName("an empty hand is named none")
  void emptyHand() {
    assertEquals("none", HandTags.name(ItemStack.EMPTY));
    assertEquals("crossbow", HandTags.name(new ItemStack(Items.CROSSBOW)));
    assertEquals("wheellock pistol", HandTags.name(new ItemStack(GunItems.WHEELLOCK_PISTOL)));
  }

  @ParameterizedTest(name = "rare {0}: {1}")
  @CsvSource({"nightborn:saw_blade, nightborn:saw_blade", "'', nightborn:silver_sword"})
  @DisplayName("the main hand is the rare weapon the fighter carries, else the kit's own")
  void mainHand(final String rare, final String expected) {
    assertEquals(
        Identifier.of(expected),
        HandTags.mainHand(
            kit("", false, false),
            rare.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(rare))));
  }

  @ParameterizedTest(name = "gun {0}, hand crossbow {1}, crucifix in hand {2}, off hand {3}: {4}")
  @CsvSource({
    "nightborn:wheellock_pistol, false, true, '', nightborn:wheellock_pistol",
    "nightborn:wheellock_pistol, true, false, '', nightborn:wheellock_pistol",
    "nightborn:musketoon, false, true, '', nightborn:musketoon",
    "'', true, false, '', nightborn:hand_crossbow",
    "'', false, true, '', nightborn:silver_crucifix",
    "'', false, false, nightborn:hunting_knife, nightborn:hunting_knife",
    "'', false, false, '', ''"
  })
  @DisplayName(
      "the off hand is the carried gun, else the hand crossbow, else the crucifix held up, else the kit's")
  void offHand(
      final String gun,
      final boolean handCrossbow,
      final boolean crucifixInHand,
      final String offHand,
      final String expected) {
    assertEquals(
        expected.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(expected)),
        HandTags.offHand(
            kit(offHand, handCrossbow, crucifixInHand),
            gun.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(gun)),
            SILVER_CRUCIFIX));
  }
}
