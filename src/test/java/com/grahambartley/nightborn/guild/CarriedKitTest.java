package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CarriedKitTest {

  private static final Identifier FAITHFUL = Identifier.of("nightborn", "faithful");
  private static final HunterKit KIT =
      new HunterKit(
          Optional.of(FAITHFUL),
          Identifier.of("nightborn", "hunting_knife"),
          Optional.empty(),
          Optional.empty(),
          0,
          Optional.of(Identifier.of("nightborn", "wooden_stake")),
          Optional.of(HunterKit.Carry.OFF_HAND),
          Optional.empty(),
          Optional.empty(),
          3,
          0.0,
          0.0);
  private static final Map<Identifier, HunterKit> KITS = Map.of(FAITHFUL, KIT);

  @ParameterizedTest(name = "wanted {0}: carries {1}")
  @CsvSource({"nightborn:faithful, nightborn:faithful", "nightborn:raid_silver, ''", "'', ''"})
  @DisplayName("a hunter carries a kit that exists and nothing for one that does not")
  void armsOnlyAKnownKit(final String wanted, final String carried) {
    final CarriedKit kit = new CarriedKit(Random.create(0L));
    kit.arm(KITS, wanted);
    assertEquals(carried, kit.idString());
    assertEquals(!carried.isEmpty(), kit.kit() != null);
  }

  @ParameterizedTest(name = "re-armed with {0}: {1} flasks")
  @CsvSource({"nightborn:faithful, 2", "'', 0"})
  @DisplayName("taking up the same kit again keeps what is left on the belt")
  void keepsTheBeltForTheSameKit(final String again, final int flasks) {
    final CarriedKit kit = new CarriedKit(Random.create(0L));
    kit.arm(KITS, FAITHFUL.toString());
    kit.belt().takeHolyWater();
    kit.arm(KITS, again);
    assertEquals(flasks, again.isEmpty() ? 0 : kit.belt().holyWater());
  }

  @ParameterizedTest(name = "armed {0}, sought {1}: seeks {2}")
  @CsvSource({"false, false, true", "false, true, false", "true, false, false"})
  @DisplayName("a hunter with no kit looks for one once")
  void seeksOnce(final boolean armed, final boolean sought, final boolean seeks) {
    final CarriedKit kit = new CarriedKit(Random.create(0L));
    kit.arm(KITS, armed ? FAITHFUL.toString() : "");
    if (sought) {
      kit.sought();
    }
    assertEquals(seeks, kit.seeks());
  }

  @ParameterizedTest(name = "{0} flasks thrown")
  @CsvSource({"0", "1", "3"})
  @DisplayName("the kit and what is left on its belt are saved and loaded")
  void savesAndLoads(final int thrown) {
    final CarriedKit kit = new CarriedKit(Random.create(0L));
    kit.arm(KITS, FAITHFUL.toString());
    for (int i = 0; i < thrown; i++) {
      kit.belt().takeHolyWater();
    }
    final NbtCompound nbt = new NbtCompound();
    kit.write(nbt, NbtOps.INSTANCE);
    final CarriedKit loaded = new CarriedKit(Random.create(0L));
    loaded.read(nbt, wanted -> loaded.arm(KITS, wanted), NbtOps.INSTANCE);
    assertEquals(FAITHFUL.toString(), loaded.idString());
    assertEquals(3 - thrown, loaded.belt().holyWater());
  }

  @ParameterizedTest(name = "saved {0}, armed with {1}: carries {2}")
  @CsvSource({
    "nightborn:faithful, nightborn:faithful, nightborn:faithful",
    "nightborn:raid_silver, nightborn:faithful, nightborn:faithful",
    "nightborn:raid_silver, '', ''"
  })
  @DisplayName("a loader that picks its own kit is handed the saved id and keeps the saved belt")
  void loadsThroughTheOwnersArming(final String saved, final String picked, final String carried) {
    final CarriedKit source = new CarriedKit(Random.create(0L));
    source.arm(KITS, FAITHFUL.toString());
    source.belt().takeHolyWater();
    final NbtCompound nbt = new NbtCompound();
    source.write(nbt, NbtOps.INSTANCE);
    nbt.putString(CarriedKit.KIT_KEY, saved);
    final CarriedKit loaded = new CarriedKit(Random.create(0L));
    final String[] handed = new String[1];
    loaded.read(
        nbt,
        wanted -> {
          handed[0] = wanted;
          loaded.arm(KITS, picked);
        },
        NbtOps.INSTANCE);
    assertEquals(saved, handed[0]);
    assertEquals(carried, loaded.idString());
    assertEquals(carried.isEmpty() ? 0 : 2, loaded.belt().holyWater());
  }

  @ParameterizedTest(name = "musketoon chance {0}: carried {1}")
  @CsvSource({"1.0, true", "0.0, false"})
  @DisplayName("a carried kit rolls its musketoon when it takes up the kit")
  void rollsTheMusketoon(final float chance, final boolean carried) {
    final Identifier master = Identifier.of("nightborn", "master");
    final HunterKit kit =
        new HunterKit(
            Optional.empty(),
            Identifier.of("nightborn", "silver_sword"),
            Optional.empty(),
            Optional.empty(),
            0,
            Optional.of(Identifier.of("nightborn", "silver_stake")),
            Optional.of(HunterKit.Carry.OFF_HAND),
            Optional.empty(),
            Optional.empty(),
            3,
            0.0,
            0.0,
            List.of(),
            Optional.empty(),
            Optional.of(
                new KitGun(
                    Identifier.of("nightborn", "musketoon"),
                    chance,
                    4,
                    Identifier.of("nightborn", "iron_shot"),
                    Optional.empty())));
    final CarriedKit carriedKit = new CarriedKit(Random.create(0L));
    carriedKit.arm(Map.of(master, kit), master.toString());
    assertEquals(carried, carriedKit.belt().carriesMusketoon());
    assertEquals(carried ? 4 : 0, carriedKit.belt().rounds());
  }
}
