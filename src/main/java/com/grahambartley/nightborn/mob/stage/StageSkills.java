package com.grahambartley.nightborn.mob.stage;

import com.grahambartley.nightborn.skill.Skill;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import net.minecraft.util.math.intprovider.IntProvider;

public record StageSkills(
    IntProvider count,
    Map<Identifier, Integer> weights,
    int otherWeight,
    boolean every,
    Optional<Integer> points,
    List<Identifier> opening,
    int powerWeight) {

  public static final int MOST_SKILLS = 64;
  public static final int MOST_POINTS = 1000;

  public static final StageSkills NONE =
      new StageSkills(ConstantIntProvider.create(0), Map.of(), 1);

  public static final Codec<StageSkills> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      IntProvider.createValidatingCodec(0, MOST_SKILLS)
                          .optionalFieldOf("count", ConstantIntProvider.create(0))
                          .forGetter(StageSkills::count),
                      Codec.unboundedMap(Identifier.CODEC, Codec.intRange(0, StageOdds.HEAVIEST))
                          .optionalFieldOf("weights", Map.of())
                          .forGetter(StageSkills::weights),
                      Codec.intRange(0, StageOdds.HEAVIEST)
                          .optionalFieldOf("other_weight", 1)
                          .forGetter(StageSkills::otherWeight),
                      Codec.BOOL.optionalFieldOf("every", false).forGetter(StageSkills::every),
                      Codec.intRange(0, MOST_POINTS)
                          .optionalFieldOf("points")
                          .forGetter(StageSkills::points),
                      Identifier.CODEC
                          .listOf()
                          .optionalFieldOf("opening", List.of())
                          .forGetter(StageSkills::opening),
                      Codec.intRange(0, StageOdds.HEAVIEST)
                          .optionalFieldOf("power_weight", 1)
                          .forGetter(StageSkills::powerWeight))
                  .apply(instance, StageSkills::new));

  public StageSkills {
    weights = Map.copyOf(weights);
    opening = List.copyOf(opening);
  }

  public StageSkills(
      final IntProvider count, final Map<Identifier, Integer> weights, final int otherWeight) {
    this(count, weights, otherWeight, false, Optional.empty(), List.of(), otherWeight);
  }

  public int weight(final Identifier skill) {
    return weights.getOrDefault(skill, otherWeight);
  }

  public int spendWeight(final Identifier id, final Skill skill) {
    return weights.getOrDefault(id, skill.active() ? powerWeight : otherWeight);
  }
}
