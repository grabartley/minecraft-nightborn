package com.grahambartley.nightborn.mob.stage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public record StageCourt(
    double gatherReach,
    double bowReach,
    String bowClip,
    int bowCooldownSeconds,
    int rebukeChance,
    int attendSeconds,
    double attendReach,
    double guardReach,
    int outingChance,
    IntProvider escorts,
    int keepHome,
    int tribute,
    int mourningFactor) {

  public static final int MOST_ESCORTS = 4;
  public static final int LARGEST_FACTOR = 10;

  public static final StageCourt PLAIN =
      new StageCourt(
          4.0, 3.0, "mourn", 90, 25, 120, 3.5, 2.5, 10, UniformIntProvider.create(1, 2), 2, 6, 3);

  public static final Codec<StageCourt> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.doubleRange(1.0, 16.0)
                          .optionalFieldOf("gather_reach", PLAIN.gatherReach)
                          .forGetter(StageCourt::gatherReach),
                      Codec.doubleRange(1.0, 8.0)
                          .optionalFieldOf("bow_reach", PLAIN.bowReach)
                          .forGetter(StageCourt::bowReach),
                      Codec.STRING
                          .optionalFieldOf("bow_clip", PLAIN.bowClip)
                          .forGetter(StageCourt::bowClip),
                      Codec.intRange(1, 1200)
                          .optionalFieldOf("bow_cooldown_seconds", PLAIN.bowCooldownSeconds)
                          .forGetter(StageCourt::bowCooldownSeconds),
                      Codec.intRange(0, 100)
                          .optionalFieldOf("rebuke_chance", PLAIN.rebukeChance)
                          .forGetter(StageCourt::rebukeChance),
                      Codec.intRange(10, 1200)
                          .optionalFieldOf("attend_seconds", PLAIN.attendSeconds)
                          .forGetter(StageCourt::attendSeconds),
                      Codec.doubleRange(1.0, 8.0)
                          .optionalFieldOf("attend_reach", PLAIN.attendReach)
                          .forGetter(StageCourt::attendReach),
                      Codec.doubleRange(1.0, 8.0)
                          .optionalFieldOf("guard_reach", PLAIN.guardReach)
                          .forGetter(StageCourt::guardReach),
                      Codec.intRange(0, 100)
                          .optionalFieldOf("outing_chance", PLAIN.outingChance)
                          .forGetter(StageCourt::outingChance),
                      IntProvider.createValidatingCodec(0, MOST_ESCORTS)
                          .optionalFieldOf("escorts", PLAIN.escorts)
                          .forGetter(StageCourt::escorts),
                      Codec.intRange(0, 32)
                          .optionalFieldOf("keep_home", PLAIN.keepHome)
                          .forGetter(StageCourt::keepHome),
                      Codec.intRange(1, 20)
                          .optionalFieldOf("tribute", PLAIN.tribute)
                          .forGetter(StageCourt::tribute),
                      Codec.intRange(1, LARGEST_FACTOR)
                          .optionalFieldOf("mourning_factor", PLAIN.mourningFactor)
                          .forGetter(StageCourt::mourningFactor))
                  .apply(instance, StageCourt::new));

  public int bowCooldownTicks() {
    return bowCooldownSeconds * 20;
  }

  public int attendTicks() {
    return attendSeconds * 20;
  }
}
