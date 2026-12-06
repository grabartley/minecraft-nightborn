package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.guild.HunterKit;
import com.grahambartley.nightborn.guild.KitGun;
import com.grahambartley.nightborn.guild.KitRare;
import com.grahambartley.nightborn.gun.GunItems;
import java.util.List;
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

  private static Optional<KitRare> rare(final String item, final String inPlaceOf) {
    return item.isEmpty()
        ? Optional.empty()
        : Optional.of(
            new KitRare(
                Identifier.of(item),
                0.25F,
                List.of(),
                inPlaceOf.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(inPlaceOf)),
                0));
  }

  @ParameterizedTest(name = "rare {0} in place of {1}: {2}")
  @CsvSource({
    "nightborn:saw_blade, '', nightborn:saw_blade",
    "'', '', nightborn:silver_sword",
    "nightborn:boar_spear, nightborn:hunting_knife, nightborn:silver_sword"
  })
  @DisplayName("the main hand is the rare weapon the fighter carries in its place, else the kit's")
  void mainHand(final String rare, final String inPlaceOf, final String expected) {
    assertEquals(
        Identifier.of(expected), HandTags.mainHand(kit("", false, false), rare(rare, inPlaceOf)));
  }

  @ParameterizedTest(name = "off hand {0}, rare {1} in place of {2}: {3}")
  @CsvSource({
    "nightborn:hunting_knife, nightborn:boar_spear, nightborn:hunting_knife, nightborn:boar_spear",
    "nightborn:hunting_knife, '', '', nightborn:hunting_knife",
    "'', nightborn:saw_blade, '', nightborn:silver_sword"
  })
  @DisplayName("the close hand is what the fighter draws up close, with its rare weapon in place")
  void closeHand(
      final String offHand, final String rare, final String inPlaceOf, final String expected) {
    assertEquals(
        Identifier.of(expected),
        HandTags.closeHand(kit(offHand, false, false), rare(rare, inPlaceOf)));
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
            SILVER_CRUCIFIX,
            Optional.empty()));
  }

  @ParameterizedTest(name = "rare {0} in place of {1}: {2}")
  @CsvSource({
    "nightborn:boar_spear, nightborn:hunting_knife, nightborn:boar_spear",
    "nightborn:saw_blade, '', nightborn:hunting_knife"
  })
  @DisplayName("a rare weapon carried in place of the off-hand item shows in the off hand")
  void offHandRare(final String rare, final String inPlaceOf, final String expected) {
    assertEquals(
        Optional.of(Identifier.of(expected)),
        HandTags.offHand(
            kit("nightborn:hunting_knife", false, false),
            Optional.empty(),
            SILVER_CRUCIFIX,
            rare(rare, inPlaceOf)));
  }
}
