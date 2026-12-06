package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.rank.RankBearer;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildFighterTest {

  private static final Identifier KNIFE = Identifier.of("nightborn", "hunting_knife");

  private static HunterKit kit(final boolean rare) {
    return new HunterKit(
        Optional.empty(),
        KNIFE,
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        0,
        0.0,
        0.0,
        rare ? List.of(KitRareTest.SAW) : List.of(),
        Optional.empty(),
        Optional.empty());
  }

  private static KitBelt belt(final HunterKit kit, final float rareRoll) {
    final KitBelt belt = new KitBelt();
    belt.fill(kit, 1.0F, rareRoll, 1.0F);
    return belt;
  }

  @ParameterizedTest(name = "kit rare {0}, roll {1}, rank {2}: {3}")
  @CsvSource({
    "true, 0.1, veteran, nightborn:saw_blade",
    "true, 0.1, master, nightborn:saw_blade",
    "true, 0.1, hunter, ''",
    "true, 0.9, master, ''",
    "false, 0.1, master, ''",
    "true, 0.1, '', ''"
  })
  @DisplayName(
      "a fighter carries its kit's rare weapon only when it rolled it and its rank wields it")
  void carriedRare(final boolean rare, final float roll, final String rank, final String expected) {
    final HunterKit kit = kit(rare);
    final Optional<Identifier> shown =
        rank.isEmpty() ? Optional.empty() : Optional.of(Identifier.of("nightborn", rank));
    assertEquals(
        expected.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(expected)),
        new RankedFighter(kit, belt(kit, roll), shown).carriedRare().map(KitRare::item));
  }

  @Test
  @DisplayName("a fighter with no rank carries no rare weapon, and one with no kit carries none")
  void unranked() {
    final HunterKit kit = kit(true);
    assertEquals(Optional.empty(), new Fighter(kit, belt(kit, 0.0F)).carriedRare());
    assertEquals(Optional.empty(), new Fighter(null, new KitBelt()).carriedRare());
  }

  private static final Identifier PISTOL = Identifier.of("nightborn", "wheellock_pistol");
  private static final Identifier MUSKETOON = Identifier.of("nightborn", "musketoon");

  private static HunterKit gunKit() {
    return new HunterKit(
        Optional.empty(),
        Identifier.of("nightborn", "silver_sword"),
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.of(
            new KitGun(PISTOL, 0.5F, 6, Identifier.of("nightborn", "iron_ball"), Optional.empty())),
        0,
        0.0,
        0.0,
        List.of(),
        Optional.empty(),
        Optional.of(
            new KitGun(
                MUSKETOON, 0.5F, 4, Identifier.of("nightborn", "iron_shot"), Optional.empty())));
  }

  @ParameterizedTest(name = "pistol roll {0}, musketoon roll {1}: {2}")
  @CsvSource({
    "0.9, 0.1, nightborn:musketoon",
    "0.1, 0.9, nightborn:wheellock_pistol",
    "0.1, 0.1, nightborn:musketoon",
    "0.9, 0.9, ''"
  })
  @DisplayName("a fighter carries only the gun its belt rolled")
  void carriedGun(final float pistolRoll, final float musketoonRoll, final String expected) {
    final KitBelt belt = new KitBelt();
    belt.fill(gunKit(), pistolRoll, 1.0F, musketoonRoll);
    assertEquals(
        expected.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(expected)),
        new Fighter(gunKit(), belt).carriedGun());
    assertEquals(Optional.empty(), new Fighter(null, belt).carriedGun());
  }

  private static class Fighter implements GuildFighter {

    private final HunterKit kit;
    private final KitBelt belt;

    Fighter(final HunterKit kit, final KitBelt belt) {
      this.kit = kit;
      this.belt = belt;
    }

    @Override
    public HunterKit carriedKit() {
      return kit;
    }

    @Override
    public KitBelt belt() {
      return belt;
    }

    @Override
    public boolean armed() {
      return false;
    }

    @Override
    public void setArmed(final boolean armed) {}

    @Override
    public void show(final HunterAction action) {}

    @Override
    public void speak(final HunterVoice voice) {}

    @Override
    public boolean foeOf(final LivingEntity target) {
      return false;
    }

    @Override
    public Optional<GuildMasterEntity> master() {
      return Optional.empty();
    }

    @Override
    public Optional<Identifier> crucifix() {
      return Optional.empty();
    }

    @Override
    public Finishing finishing() {
      return null;
    }

    @Override
    public boolean carriesStake() {
      return false;
    }

    @Override
    public void drawStake() {}
  }

  private static final class RankedFighter extends Fighter implements RankBearer {

    private final Optional<Identifier> rank;

    RankedFighter(final HunterKit kit, final KitBelt belt, final Optional<Identifier> rank) {
      super(kit, belt);
      this.rank = rank;
    }

    @Override
    public Optional<Identifier> shownRank() {
      return rank;
    }
  }
}
