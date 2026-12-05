package com.grahambartley.nightborn.guild.veteran;

import com.grahambartley.nightborn.guild.HunterKit;
import com.grahambartley.nightborn.guild.build.HunterBuild;
import com.grahambartley.nightborn.mob.brain.Mind;
import com.grahambartley.nightborn.mob.brain.Sharpness;
import com.grahambartley.nightborn.mob.combat.Presence;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record Veteran(
    Identifier weapon,
    Optional<Identifier> stake,
    Optional<Identifier> crucifix,
    double healthScale,
    double armor,
    List<Identifier> attacks,
    Optional<Identifier> rank,
    Optional<Integer> thinkTicks,
    Optional<Sharpness> sharpness,
    Optional<Presence> presence) {

  public static final double MOST_SCALE = 16.0;
  public static final double MOST_ARMOR = 30.0;

  public static final Codec<Veteran> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("weapon").forGetter(Veteran::weapon),
                      Identifier.CODEC.optionalFieldOf("stake").forGetter(Veteran::stake),
                      Identifier.CODEC.optionalFieldOf("crucifix").forGetter(Veteran::crucifix),
                      Codec.doubleRange(1.0, MOST_SCALE)
                          .optionalFieldOf("health_scale", 1.0)
                          .forGetter(Veteran::healthScale),
                      Codec.doubleRange(0.0, MOST_ARMOR)
                          .optionalFieldOf("armor", 0.0)
                          .forGetter(Veteran::armor),
                      Identifier.CODEC
                          .listOf()
                          .optionalFieldOf("attacks", List.of())
                          .forGetter(Veteran::attacks),
                      Identifier.CODEC.optionalFieldOf("rank").forGetter(Veteran::rank),
                      Codec.intRange(1, HunterBuild.MOST_THINK_TICKS)
                          .optionalFieldOf("think_ticks")
                          .forGetter(Veteran::thinkTicks),
                      Sharpness.CODEC.optionalFieldOf("sharpness").forGetter(Veteran::sharpness),
                      Presence.CODEC.optionalFieldOf("presence").forGetter(Veteran::presence))
                  .apply(instance, Veteran::new));

  public Veteran {
    attacks = List.copyOf(attacks);
  }

  public Mind mind(final Mind ranked) {
    return new Mind(
        thinkTicks.orElse(ranked.thinkTicks()),
        sharpness.orElse(ranked.sharpness()),
        ranked.disposition());
  }

  public HunterKit kit() {
    return HunterKit.melee(weapon, stake, crucifix.isPresent());
  }

  public double health(final double hunterHealth) {
    return hunterHealth * healthScale;
  }
}
