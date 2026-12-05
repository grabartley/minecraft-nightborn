package com.grahambartley.nightborn.guild;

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
    Optional<CrucifixPlace> crucifix,
    int holyWater,
    double meleeWithin,
    double rangedBeyond) {

  public static final int MOST_BOLTS = 64;
  public static final int MOST_HOLY_WATER = 16;
  public static final double MOST_RANGE = 32.0;

  public enum CrucifixPlace implements StringIdentifiable {
    OFF_HAND("off_hand"),
    BELT("belt");

    public static final Codec<CrucifixPlace> CODEC =
        StringIdentifiable.createCodec(CrucifixPlace::values);

    private final String name;

    CrucifixPlace(final String name) {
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
                      CrucifixPlace.CODEC
                          .optionalFieldOf("crucifix")
                          .forGetter(HunterKit::crucifix),
                      Codec.intRange(0, MOST_HOLY_WATER)
                          .optionalFieldOf("holy_water", 0)
                          .forGetter(HunterKit::holyWater),
                      Codec.doubleRange(0.0, MOST_RANGE)
                          .optionalFieldOf("melee_within", 0.0)
                          .forGetter(HunterKit::meleeWithin),
                      Codec.doubleRange(0.0, MOST_RANGE)
                          .optionalFieldOf("ranged_beyond", 0.0)
                          .forGetter(HunterKit::rangedBeyond))
                  .apply(instance, HunterKit::new));

  public static HunterKit melee(
      final Identifier weapon, final Optional<Identifier> stake, final boolean crucifix) {
    return new HunterKit(
        Optional.empty(),
        weapon,
        Optional.empty(),
        Optional.empty(),
        0,
        stake,
        crucifix ? Optional.of(CrucifixPlace.BELT) : Optional.empty(),
        0,
        0.0,
        0.0);
  }

  public boolean ranged() {
    return bolt.isPresent() && bolts > 0;
  }

  public boolean raisesCrucifix() {
    return crucifix.isPresent();
  }

  public boolean crucifixInHand() {
    return crucifix.filter(place -> place == CrucifixPlace.OFF_HAND).isPresent();
  }

  public Identifier main(final Grip grip) {
    return switch (grip) {
      case FIGHT -> mainHand;
      case CLOSE -> offHand.orElse(mainHand);
      case FINISH -> stake.orElse(mainHand);
    };
  }

  public Optional<Identifier> off(final Grip grip, final Optional<Identifier> crucifixItem) {
    if (crucifixInHand()) {
      return crucifixItem;
    }
    return grip == Grip.CLOSE ? Optional.empty() : offHand;
  }

  public boolean swaps(final Optional<Identifier> held, final Grip grip) {
    return held.filter(item -> !item.equals(main(grip))).isPresent();
  }
}
