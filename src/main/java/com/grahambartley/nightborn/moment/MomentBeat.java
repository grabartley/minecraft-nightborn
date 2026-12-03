package com.grahambartley.nightborn.moment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;

public record MomentBeat(
    Optional<Integer> tick,
    Optional<Float> at,
    Optional<Sound> sound,
    Optional<Burst> burst,
    Optional<Clip> clip,
    Optional<Equip> equip,
    boolean eyes) {

  static final int LONGEST_TICKS = 1200;

  public enum Actor implements StringIdentifiable {
    SUBJECT("subject"),
    OFFICIANT("officiant");

    static final Codec<Actor> CODEC = StringIdentifiable.createCodec(Actor::values);

    private final String name;

    Actor(final String name) {
      this.name = name;
    }

    @Override
    public String asString() {
      return name;
    }
  }

  public record Sound(
      Identifier sound, float volume, float pitch, SoundCategory category, boolean sustained) {

    static final Codec<SoundCategory> CATEGORY =
        Codec.STRING.comapFlatMap(
            name ->
                Arrays.stream(SoundCategory.values())
                    .filter(category -> category.getName().equals(name))
                    .findFirst()
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "No sound category named " + name)),
            SoundCategory::getName);

    static final Codec<Sound> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Identifier.CODEC.fieldOf("sound").forGetter(Sound::sound),
                        Codec.floatRange(0.0F, 4.0F)
                            .optionalFieldOf("volume", 1.0F)
                            .forGetter(Sound::volume),
                        Codec.floatRange(0.5F, 2.0F)
                            .optionalFieldOf("pitch", 1.0F)
                            .forGetter(Sound::pitch),
                        CATEGORY
                            .optionalFieldOf("category", SoundCategory.PLAYERS)
                            .forGetter(Sound::category),
                        Codec.BOOL.optionalFieldOf("sustained", false).forGetter(Sound::sustained))
                    .apply(instance, Sound::new));
  }

  public record Burst(Identifier particle, int count, double spread, double speed, double height) {

    static final Codec<Burst> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Identifier.CODEC.fieldOf("particle").forGetter(Burst::particle),
                        Codec.intRange(1, 256).fieldOf("count").forGetter(Burst::count),
                        Codec.doubleRange(0.0, 8.0)
                            .optionalFieldOf("spread", 0.0)
                            .forGetter(Burst::spread),
                        Codec.doubleRange(0.0, 4.0)
                            .optionalFieldOf("speed", 0.0)
                            .forGetter(Burst::speed),
                        Codec.doubleRange(0.0, 2.0)
                            .optionalFieldOf("height", 0.5)
                            .forGetter(Burst::height))
                    .apply(instance, Burst::new));
  }

  public record Clip(Actor actor, String name) {

    static final Codec<Clip> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Actor.CODEC.fieldOf("actor").forGetter(Clip::actor),
                        Codec.STRING.fieldOf("name").forGetter(Clip::name))
                    .apply(instance, Clip::new));
  }

  public record Equip(EquipmentSlot slot, Optional<Identifier> item) {

    static final Codec<Equip> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        EquipmentSlot.CODEC.fieldOf("slot").forGetter(Equip::slot),
                        Identifier.CODEC.optionalFieldOf("item").forGetter(Equip::item))
                    .apply(instance, Equip::new));
  }

  public static final Codec<MomentBeat> CODEC =
      RecordCodecBuilder.<MomentBeat>create(
              instance ->
                  instance
                      .group(
                          Codec.intRange(0, LONGEST_TICKS)
                              .optionalFieldOf("tick")
                              .forGetter(MomentBeat::tick),
                          Codec.floatRange(0.0F, 1.0F)
                              .optionalFieldOf("at")
                              .forGetter(MomentBeat::at),
                          Sound.CODEC.optionalFieldOf("sound").forGetter(MomentBeat::sound),
                          Burst.CODEC.optionalFieldOf("burst").forGetter(MomentBeat::burst),
                          Clip.CODEC.optionalFieldOf("clip").forGetter(MomentBeat::clip),
                          Equip.CODEC.optionalFieldOf("equip").forGetter(MomentBeat::equip),
                          Codec.BOOL.optionalFieldOf("eyes", false).forGetter(MomentBeat::eyes))
                      .apply(instance, MomentBeat::new))
          .validate(
              beat ->
                  beat.tick().isPresent() != beat.at().isPresent()
                      ? DataResult.success(beat)
                      : DataResult.error(() -> "A beat is timed by exactly one of tick and at"));

  public int tick(final int cameraTicks) {
    final int camera = Math.max(0, cameraTicks);
    return tick.orElseGet(() -> Math.round(at.orElse(0.0F) * camera));
  }
}
