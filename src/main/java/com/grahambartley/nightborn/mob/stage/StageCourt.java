package com.grahambartley.nightborn.mob.stage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public record StageCourt(
    double gatherReach,
    CourtBow bow,
    int rebukeChance,
    int attendSeconds,
    double attendReach,
    int approachTicks,
    double guardReach,
    int outingChance,
    IntProvider escorts,
    double escortWithin,
    int keepHome,
    int tribute,
    double tributeReach,
    int mourningFactor) {

  public static final int MOST_ESCORTS = 4;
  public static final int LARGEST_FACTOR = 10;

  public static final StageCourt PLAIN =
      new StageCourt(
          4.0,
          CourtBow.PLAIN,
          25,
          120,
          3.5,
          400,
          2.5,
          10,
          UniformIntProvider.create(1, 2),
          6.0,
          2,
          6,
          2.0,
          3);

  public static final Codec<StageCourt> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.doubleRange(1.0, 16.0)
                          .optionalFieldOf("gather_reach", PLAIN.gatherReach)
                          .forGetter(StageCourt::gatherReach),
                      CourtBow.CODEC.optionalFieldOf("bow", PLAIN.bow).forGetter(StageCourt::bow),
                      Codec.intRange(0, 100)
                          .optionalFieldOf("rebuke_chance", PLAIN.rebukeChance)
                          .forGetter(StageCourt::rebukeChance),
                      Codec.intRange(10, 1200)
                          .optionalFieldOf("attend_seconds", PLAIN.attendSeconds)
                          .forGetter(StageCourt::attendSeconds),
                      Codec.doubleRange(1.0, 8.0)
                          .optionalFieldOf("attend_reach", PLAIN.attendReach)
                          .forGetter(StageCourt::attendReach),
                      Codec.intRange(20, 1200)
                          .optionalFieldOf("approach_ticks", PLAIN.approachTicks)
                          .forGetter(StageCourt::approachTicks),
                      Codec.doubleRange(1.0, 8.0)
                          .optionalFieldOf("guard_reach", PLAIN.guardReach)
                          .forGetter(StageCourt::guardReach),
                      Codec.intRange(0, 100)
                          .optionalFieldOf("outing_chance", PLAIN.outingChance)
                          .forGetter(StageCourt::outingChance),
                      IntProvider.createValidatingCodec(0, MOST_ESCORTS)
                          .optionalFieldOf("escorts", PLAIN.escorts)
                          .forGetter(StageCourt::escorts),
                      Codec.doubleRange(2.0, 16.0)
                          .optionalFieldOf("escort_within", PLAIN.escortWithin)
                          .forGetter(StageCourt::escortWithin),
                      Codec.intRange(0, 32)
                          .optionalFieldOf("keep_home", PLAIN.keepHome)
                          .forGetter(StageCourt::keepHome),
                      Codec.intRange(1, 20)
                          .optionalFieldOf("tribute", PLAIN.tribute)
                          .forGetter(StageCourt::tribute),
                      Codec.doubleRange(1.0, 4.0)
                          .optionalFieldOf("tribute_reach", PLAIN.tributeReach)
                          .forGetter(StageCourt::tributeReach),
                      Codec.intRange(1, LARGEST_FACTOR)
                          .optionalFieldOf("mourning_factor", PLAIN.mourningFactor)
                          .forGetter(StageCourt::mourningFactor))
                  .apply(instance, StageCourt::new));

  public int attendTicks() {
    return attendSeconds * 20;
  }
}
