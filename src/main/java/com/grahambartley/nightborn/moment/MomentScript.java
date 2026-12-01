package com.grahambartley.nightborn.moment;

import com.grahambartley.nightborn.Nightborn;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

public record MomentScript(
    Optional<Integer> cameraTicks,
    List<MomentBeat> beats,
    Optional<Officiant> officiant,
    List<MomentShot> camera) {

  public static final RegistryKey<Registry<MomentScript>> KEY =
      RegistryKey.ofRegistry(Identifier.of(Nightborn.MOD_ID, "moment"));

  public static final MomentScript SILENT =
      new MomentScript(Optional.empty(), List.of(), Optional.empty(), List.of());

  public record Officiant(double distance, int settleTicks, int resumeTick) {

    static final Codec<Officiant> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.doubleRange(0.5, 8.0)
                            .fieldOf("distance")
                            .forGetter(Officiant::distance),
                        Codec.intRange(0, MomentBeat.LONGEST_TICKS)
                            .fieldOf("settle_ticks")
                            .forGetter(Officiant::settleTicks),
                        Codec.intRange(0, MomentBeat.LONGEST_TICKS)
                            .fieldOf("resume_tick")
                            .forGetter(Officiant::resumeTick))
                    .apply(instance, Officiant::new));
  }

  public static final Codec<MomentScript> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, MomentBeat.LONGEST_TICKS)
                          .optionalFieldOf("camera_ticks")
                          .forGetter(MomentScript::cameraTicks),
                      MomentBeat.CODEC.listOf().fieldOf("beats").forGetter(MomentScript::beats),
                      Officiant.CODEC
                          .optionalFieldOf("officiant")
                          .forGetter(MomentScript::officiant),
                      MomentShot.CODEC
                          .listOf()
                          .optionalFieldOf("camera", List.of())
                          .forGetter(MomentScript::camera))
                  .apply(instance, MomentScript::new));

  public static void register() {
    DynamicRegistries.registerSynced(KEY, CODEC);
  }

  public static MomentScript of(final DynamicRegistryManager registries, final Moment moment) {
    return registries
        .getOptional(KEY)
        .flatMap(scripts -> scripts.getOrEmpty(moment.id()))
        .orElse(SILENT);
  }

  public int cameraTicks(final int configured) {
    return cameraTicks.orElse(configured);
  }
}
