package com.grahambartley.nightborn.moment;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

final class MomentAssets {

  static final Path SCRIPTS = Path.of("src/main/resources/data/nightborn/nightborn/moment");
  static final Path CLIPS = Path.of("src/client/resources/assets/nightborn/animations/entity");

  private MomentAssets() {}

  static MomentScript script(final Moment moment) throws IOException {
    try (Reader reader =
        Files.newBufferedReader(SCRIPTS.resolve(moment.id().getPath() + ".json"))) {
      return MomentScript.CODEC
          .parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
          .getOrThrow();
    }
  }

  static int clipTicks(final String file, final String clip) throws IOException {
    try (Reader reader = Files.newBufferedReader(CLIPS.resolve(file + ".animation.json"))) {
      final JsonObject clips =
          JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("animations");
      return clips.has(clip)
          ? Math.round(clips.getAsJsonObject(clip).get("animation_length").getAsFloat() * 20.0F)
          : -1;
    }
  }
}
