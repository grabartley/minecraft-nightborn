package com.grahambartley.nightborn.ward;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.censer.Incense;
import com.grahambartley.nightborn.coating.Coat;
import com.grahambartley.nightborn.coating.Coating;
import com.grahambartley.nightborn.coating.Coatings;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.shared.guns.api.GunContents;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BurningHandsTest {

  private static final Path DATA = Path.of("src/main/resources/data");
  private static final Path TAG = DATA.resolve("nightborn/tags/item/burns_vampire_hands.json");

  @ParameterizedTest(name = "tagged {0}, coated {1}, holy water {2}: burns {3}")
  @CsvSource({
    "true, false, false, true",
    "false, true, false, true",
    "false, false, true, true",
    "false, false, false, false"
  })
  @DisplayName("silver, a coating, a blessing or holy water burns a vampire's hand")
  void burnsOnAnyMark(
      final boolean tagged, final boolean coated, final boolean holyWater, final boolean burns) {
    assertEquals(burns, BurningHands.burns(tagged, coated, holyWater));
  }

  @ParameterizedTest(name = "loaded {0}, coated round {1}: burns {2}")
  @CsvSource({"true, true, true", "true, false, false", "false, false, false"})
  @DisplayName("a gun burns a vampire's hand as the round loaded in it would")
  void gunBurnsAsItsRound(final boolean loaded, final boolean coated, final boolean burns) {
    final ItemStack round = new ItemStack(GunItems.IRON_BALL);
    if (coated) {
      round.set(Coatings.COAT, new Coat(Coating.GARLIC, 0, -1L, 0));
    }
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    GunContents.loaded(loaded ? round : ItemStack.EMPTY, List.of()).putIn(gun);
    assertEquals(burns, BurningHands.burns(gun));
  }

  @ParameterizedTest(name = "coated round in the magazine {0}: burns {0}")
  @ValueSource(booleans = {true, false})
  @DisplayName("a gun burns a vampire's hand for any round in it, not only the next one")
  void gunBurnsAsItsMagazine(final boolean coated) {
    final ItemStack round = new ItemStack(GunItems.IRON_BALL);
    if (coated) {
      round.set(Coatings.COAT, new Coat(Coating.GARLIC, 0, -1L, 0));
    }
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    GunContents.loaded(new ItemStack(GunItems.IRON_BALL), List.of(round)).putIn(gun);
    assertEquals(coated, BurningHands.burns(gun));
  }

  @ParameterizedTest(name = "{0}: in the tag {1}")
  @CsvSource({
    "nightborn:silver_sword, true",
    "nightborn:silver_axe, true",
    "nightborn:silver_stake, true",
    "nightborn:ashen_silver_sword, true",
    "nightborn:ashen_silver_axe, true",
    "nightborn:ashen_silver_stake, true",
    "nightborn:silver_saw_blade, true",
    "nightborn:ashen_silver_saw_blade, true",
    "nightborn:silver_chain, true",
    "nightborn:ashen_silver_chain, true",
    "nightborn:silver_bolt, true",
    "#nightborn:crucifixes, true",
    "nightborn:holy_water_bolt, true",
    "nightborn:wooden_stake, false",
    "nightborn:hunting_knife, false",
    "nightborn:saw_blade, false",
    "nightborn:silver_ingot, false",
    "nightborn:silver_ball, true",
    "nightborn:iron_ball, false",
    "nightborn:wheellock_pistol, false"
  })
  @DisplayName("the tag holds silver arms, holy water bolts and crucifixes, not wood, iron or bars")
  void tagHoldsSilverNotWood(final String entry, final boolean listed) throws IOException {
    assertEquals(listed, entries(TAG).contains(entry));
  }

  private static List<String> entries(final Path tag) throws IOException {
    final List<String> entries = new ArrayList<>();
    for (final var value :
        JsonParser.parseString(Files.readString(tag))
            .getAsJsonObject()
            .getAsJsonArray("values")
            .asList()) {
      final String entry = value.getAsString();
      entries.add(entry);
      if (entry.startsWith("#")) {
        final Identifier id = Identifier.of(entry.substring(1));
        final Path nested =
            DATA.resolve(id.getNamespace()).resolve("tags/item").resolve(id.getPath() + ".json");
        if (Files.exists(nested)) {
          entries.addAll(entries(nested));
        }
      }
    }
    return entries;
  }

  @ParameterizedTest(name = "{0} swings left: burns {1}")
  @CsvSource({"60, true", "1, true", "0, false"})
  @DisplayName("an iron censer burns a vampire's hand only while its incense burns")
  void censerBurnsWhileLit(final int left, final boolean burns) {
    final ItemStack censer = new ItemStack(TrickItems.CENSER_FLAIL);
    censer.set(CenserComponents.INCENSE, new Incense(left, 60));
    assertEquals(burns, BurningHands.burns(censer));
  }
}
