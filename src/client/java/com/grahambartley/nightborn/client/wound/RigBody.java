package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;

public record RigBody(Map<BodyPart, RigPart> parts) {

  public static final RigBody NONE = new RigBody(Map.of());

  public static final Codec<RigBody> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.unboundedMap(BodyPart.CODEC, RigPart.CODEC)
                          .fieldOf("parts")
                          .forGetter(RigBody::parts))
                  .apply(instance, RigBody::new));

  public Optional<RigPart> part(final BodyPart part) {
    return Optional.ofNullable(parts.get(part));
  }

  public Optional<Map.Entry<BodyPart, RigPart>> owner(final String bone) {
    return parts.entrySet().stream().filter(entry -> entry.getValue().names(bone)).findFirst();
  }
}
