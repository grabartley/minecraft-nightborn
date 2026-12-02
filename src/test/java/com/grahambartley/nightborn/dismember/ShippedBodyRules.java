package com.grahambartley.nightborn.dismember;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ShippedBodyRules {

  private static final Path RULES =
      Path.of("src/main/resources/data/nightborn/nightborn/body_rule");

  private ShippedBodyRules() {}

  public static BodyRule of(final String id) {
    try {
      return BodyRule.CODEC
          .parse(
              JsonOps.INSTANCE,
              JsonParser.parseString(Files.readString(RULES.resolve(id + ".json"))))
          .getOrThrow();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
