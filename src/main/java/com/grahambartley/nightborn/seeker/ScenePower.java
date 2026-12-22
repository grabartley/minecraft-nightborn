package com.grahambartley.nightborn.seeker;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;

public record ScenePower(float range, float killRadius, int freshTicks) implements PowerKind {

  public static final Codec<ScenePower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 16.0F).fieldOf("range").forGetter(ScenePower::range),
                      Codec.floatRange(0.5F, 16.0F)
                          .fieldOf("kill_radius")
                          .forGetter(ScenePower::killRadius),
                      Codec.intRange(20, Scenes.LONGEST_TICKS)
                          .fieldOf("fresh_ticks")
                          .forGetter(ScenePower::freshTicks))
                  .apply(instance, ScenePower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        Scenes.read(attempt.caster(), this),
        PowerUse.Verdict.NO_SCENE,
        scene -> {
          if (attempt.caster() instanceof ServerPlayerEntity hunter) {
            SceneReport.tell(hunter, scene);
          }
          attempt.caster().swingHand(Hand.MAIN_HAND, true);
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(SeekerPowers.ONE_ONLY);
  }
}
