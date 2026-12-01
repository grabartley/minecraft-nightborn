package com.grahambartley.nightborn.mob.stage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record CourtTribute(int blood, double reach, String giveClip, String takeClip) {

  public static final CourtTribute PLAIN =
      new CourtTribute(6, 2.0, "use_item_right", "use_item_left");

  public static final Codec<CourtTribute> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, 20)
                          .optionalFieldOf("blood", PLAIN.blood)
                          .forGetter(CourtTribute::blood),
                      Codec.doubleRange(1.0, 4.0)
                          .optionalFieldOf("reach", PLAIN.reach)
                          .forGetter(CourtTribute::reach),
                      Codec.STRING
                          .optionalFieldOf("give_clip", PLAIN.giveClip)
                          .forGetter(CourtTribute::giveClip),
                      Codec.STRING
                          .optionalFieldOf("take_clip", PLAIN.takeClip)
                          .forGetter(CourtTribute::takeClip))
                  .apply(instance, CourtTribute::new));
}
