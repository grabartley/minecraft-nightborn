package com.grahambartley.nightborn.dismember;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record RegrowStages(float closedUntil, float boneUntil) {

  public static final RegrowStages DEFAULT = new RegrowStages(0.25F, 0.6F);

  public static final Codec<RegrowStages> CODEC =
      RecordCodecBuilder.<RegrowStages>create(
              instance ->
                  instance
                      .group(
                          Codec.floatRange(0.0F, 1.0F)
                              .fieldOf("closed_until")
                              .forGetter(RegrowStages::closedUntil),
                          Codec.floatRange(0.0F, 1.0F)
                              .fieldOf("bone_until")
                              .forGetter(RegrowStages::boneUntil))
                      .apply(instance, RegrowStages::new))
          .validate(RegrowStages::check);

  static DataResult<RegrowStages> check(final RegrowStages stages) {
    return stages.closedUntil <= stages.boneUntil
        ? DataResult.success(stages)
        : DataResult.error(() -> "the bone stage cannot end before it starts, got " + stages);
  }

  public WoundStage stage(final Regrow regrow) {
    final float grown = regrow.grown();
    if (grown < closedUntil) {
      return WoundStage.CLOSED;
    }
    return grown < boneUntil ? WoundStage.BONE : WoundStage.FLESH;
  }
}
