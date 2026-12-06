package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.Nightborn;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;

public record HunterKit(
    Optional<Identifier> path,
    Identifier mainHand,
    Optional<Identifier> offHand,
    Optional<Identifier> bolt,
    int bolts,
    Optional<Identifier> stake,
    Optional<Carry> crucifix,
    Optional<Carry> handCrossbow,
    Optional<KitGun> pistol,
    int holyWater,
    double meleeWithin,
    double rangedBeyond,
    Optional<KitRare> rareMainHand,
    Optional<KitBeltWeapon> beltWeapon,
    Optional<KitGun> musketoon) {

  public static final Identifier HAND_CROSSBOW = Identifier.of(Nightborn.MOD_ID, "hand_crossbow");

  public static final int MOST_BOLTS = 64;
  public static final int MOST_HOLY_WATER = 16;
  public static final double MOST_RANGE = 32.0;

  public enum Carry implements StringIdentifiable {
    OFF_HAND("off_hand"),
    BELT("belt");

    public static final Codec<Carry> CODEC = StringIdentifiable.createCodec(Carry::values);

    private final String name;

    Carry(final String name) {
      this.name = name;
    }

    @Override
    public String asString() {
      return name;
    }
  }

  public enum Grip {
    FIGHT,
    CLOSE,
    REACH,
    FINISH
  }

  public static final Codec<HunterKit> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.optionalFieldOf("path").forGetter(HunterKit::path),
                      Identifier.CODEC.fieldOf("main_hand").forGetter(HunterKit::mainHand),
                      Identifier.CODEC.optionalFieldOf("off_hand").forGetter(HunterKit::offHand),
                      Identifier.CODEC.optionalFieldOf("bolt").forGetter(HunterKit::bolt),
                      Codec.intRange(0, MOST_BOLTS)
                          .optionalFieldOf("bolts", 0)
                          .forGetter(HunterKit::bolts),
                      Identifier.CODEC.optionalFieldOf("stake").forGetter(HunterKit::stake),
                      Carry.CODEC.optionalFieldOf("crucifix").forGetter(HunterKit::crucifix),
                      Carry.CODEC
                          .optionalFieldOf("hand_crossbow")
                          .forGetter(HunterKit::handCrossbow),
                      KitGun.CODEC.optionalFieldOf("pistol").forGetter(HunterKit::pistol),
                      Codec.intRange(0, MOST_HOLY_WATER)
                          .optionalFieldOf("holy_water", 0)
                          .forGetter(HunterKit::holyWater),
                      Codec.doubleRange(0.0, MOST_RANGE)
                          .optionalFieldOf("melee_within", 0.0)
                          .forGetter(HunterKit::meleeWithin),
                      Codec.doubleRange(0.0, MOST_RANGE)
                          .optionalFieldOf("ranged_beyond", 0.0)
                          .forGetter(HunterKit::rangedBeyond),
                      KitRare.CODEC
                          .optionalFieldOf("rare_main_hand")
                          .forGetter(HunterKit::rareMainHand),
                      KitBeltWeapon.CODEC
                          .optionalFieldOf("belt_weapon")
                          .forGetter(HunterKit::beltWeapon),
                      KitGun.CODEC.optionalFieldOf("musketoon").forGetter(HunterKit::musketoon))
                  .apply(instance, HunterKit::new));

  public HunterKit(
      final Optional<Identifier> path,
      final Identifier mainHand,
      final Optional<Identifier> offHand,
      final Optional<Identifier> bolt,
      final int bolts,
      final Optional<Identifier> stake,
      final Optional<Carry> crucifix,
      final Optional<Carry> handCrossbow,
      final Optional<KitGun> pistol,
      final int holyWater,
      final double meleeWithin,
      final double rangedBeyond,
      final Optional<KitRare> rareMainHand,
      final Optional<KitBeltWeapon> beltWeapon) {
    this(
        path,
        mainHand,
        offHand,
        bolt,
        bolts,
        stake,
        crucifix,
        handCrossbow,
        pistol,
        holyWater,
        meleeWithin,
        rangedBeyond,
        rareMainHand,
        beltWeapon,
        Optional.empty());
  }

  public HunterKit(
      final Optional<Identifier> path,
      final Identifier mainHand,
      final Optional<Identifier> offHand,
      final Optional<Identifier> bolt,
      final int bolts,
      final Optional<Identifier> stake,
      final Optional<Carry> crucifix,
      final Optional<Carry> handCrossbow,
      final Optional<KitGun> pistol,
      final int holyWater,
      final double meleeWithin,
      final double rangedBeyond) {
    this(
        path,
        mainHand,
        offHand,
        bolt,
        bolts,
        stake,
        crucifix,
        handCrossbow,
        pistol,
        holyWater,
        meleeWithin,
        rangedBeyond,
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
  }

  public Optional<KitGun> gun(final boolean musketoonCarried) {
    return musketoonCarried ? musketoon : pistol;
  }

  public boolean pouch() {
    return bolt.isPresent() && bolts > 0;
  }

  public boolean ranged() {
    return pouch() && !handCrossbowInHand();
  }

  public boolean handCrossbowInHand() {
    return handCrossbow.filter(place -> place == Carry.OFF_HAND).isPresent();
  }

  public boolean raisesCrucifix() {
    return crucifix.isPresent();
  }

  public boolean crucifixInHand() {
    return crucifix.filter(place -> place == Carry.OFF_HAND).isPresent();
  }

  public Optional<Identifier> rare(final boolean carried, final Optional<Identifier> rank) {
    return rareMainHand.filter(rare -> carried && rare.wields(rank)).map(KitRare::item);
  }

  public Identifier main(final Grip grip, final Optional<Identifier> rare) {
    return grip == Grip.FIGHT ? rare.orElse(mainHand) : main(grip);
  }

  public boolean drawsAtReach(
      final boolean wasDrawn, final double distance, final boolean reachable) {
    return beltWeapon.filter(weapon -> weapon.drawn(wasDrawn, distance, reachable)).isPresent();
  }

  public boolean swaps(
      final Optional<Identifier> held, final Grip grip, final Optional<Identifier> rare) {
    return held.filter(item -> !item.equals(main(grip, rare))).isPresent();
  }

  public Identifier main(final Grip grip) {
    return switch (grip) {
      case FIGHT -> mainHand;
      case CLOSE -> offHand.orElse(mainHand);
      case REACH -> beltWeapon.map(KitBeltWeapon::item).orElse(mainHand);
      case FINISH -> stake.orElse(mainHand);
    };
  }

  public Optional<Identifier> off(final Grip grip, final Optional<Identifier> crucifixItem) {
    if (crucifixInHand()) {
      return crucifixItem;
    }
    if (handCrossbowInHand() || handCrossbow.isPresent() && grip == Grip.CLOSE) {
      return Optional.of(HAND_CROSSBOW);
    }
    return grip == Grip.CLOSE ? Optional.empty() : offHand;
  }

  public boolean swaps(final Optional<Identifier> held, final Grip grip) {
    return held.filter(item -> !item.equals(main(grip))).isPresent();
  }
}
