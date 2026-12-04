package com.grahambartley.nightborn.speech;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.util.dynamic.Codecs;

public record SpeechLines(List<String> lines) {

  public static final Codec<SpeechLines> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codecs.nonEmptyList(Codec.STRING.listOf())
                          .fieldOf("lines")
                          .forGetter(SpeechLines::lines))
                  .apply(instance, SpeechLines::new));

  public SpeechLines {
    if (lines.isEmpty()) {
      throw new IllegalArgumentException("A speech entry needs at least one line");
    }
    lines = List.copyOf(lines);
  }

  public String key(final int roll) {
    return lines.get(Math.floorMod(roll, lines.size()));
  }

  public Text pick(final int roll, final Object... args) {
    return Text.translatable(key(roll), args);
  }
}
