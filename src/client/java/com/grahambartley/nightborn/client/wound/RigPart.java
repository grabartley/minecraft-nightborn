package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record RigPart(
    String bone, Optional<String> stump, String wound, String cut, Optional<String> silver) {

  public static final Codec<RigPart> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING.fieldOf("bone").forGetter(RigPart::bone),
                      Codec.STRING.optionalFieldOf("stump").forGetter(RigPart::stump),
                      Codec.STRING.fieldOf("wound").forGetter(RigPart::wound),
                      Codec.STRING.fieldOf("cut").forGetter(RigPart::cut),
                      Codec.STRING.optionalFieldOf("silver").forGetter(RigPart::silver))
                  .apply(instance, RigPart::new));

  public boolean names(final String name) {
    return bone.equals(name)
        || wound.equals(name)
        || cut.equals(name)
        || stump.filter(name::equals).isPresent();
  }

  public String silverBone(final BodyPart part) {
    return silver.orElse(part.asString());
  }

  public boolean cutEnd(final String bone, final boolean insideCut) {
    return insideCut || cut.equals(bone);
  }
}
