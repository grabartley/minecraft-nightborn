package com.grahambartley.nightborn.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

public record SkillPower(
    int blood,
    int cooldownTicks,
    List<StatusEffectInstance> effects,
    Optional<PowerSound> sound,
    Optional<PowerSound> endSound,
    List<PowerKind> kinds,
    Optional<MobPowerUse> mob,
    boolean mobsNeverUse,
    PowerBody body) {

  public static final Codec<SkillPower> CODEC =
      RecordCodecBuilder.<SkillPower>create(
              instance ->
                  instance
                      .group(
                          Codec.intRange(0, 20).fieldOf("blood").forGetter(SkillPower::blood),
                          Codec.intRange(0, 72000)
                              .fieldOf("cooldown_ticks")
                              .forGetter(SkillPower::cooldownTicks),
                          StatusEffectInstance.CODEC
                              .listOf()
                              .optionalFieldOf("effects", List.of())
                              .forGetter(SkillPower::effects),
                          PowerSound.CODEC.optionalFieldOf("sound").forGetter(SkillPower::sound),
                          PowerSound.CODEC
                              .optionalFieldOf("end_sound")
                              .forGetter(SkillPower::endSound),
                          PowerKinds.CODEC.forGetter(SkillPower::kinds),
                          MobPowerUse.CODEC.optionalFieldOf("mob").forGetter(SkillPower::mob),
                          Codec.BOOL
                              .optionalFieldOf("mobs_never_use", false)
                              .forGetter(SkillPower::mobsNeverUse),
                          PowerBody.CODEC.forGetter(SkillPower::body))
                      .apply(instance, SkillPower::new))
          .validate(SkillPower::oneOfEachGroup);

  public SkillPower {
    effects = List.copyOf(effects);
    kinds =
        kinds.stream().sorted(Comparator.comparing(kind -> !in(PowerGroup.MOVES, kind))).toList();
  }

  public Optional<String> clip() {
    return body.clip();
  }

  public <P extends PowerKind> Optional<P> kind(final Class<P> type) {
    return kinds.stream().filter(type::isInstance).map(type::cast).findFirst();
  }

  public boolean has(final Class<? extends PowerKind> type) {
    return kind(type).isPresent();
  }

  public boolean has(final PowerTrait trait) {
    return kinds.stream().anyMatch(kind -> kind.traits().contains(trait));
  }

  public boolean has(final PowerGroup group) {
    return kinds.stream().anyMatch(kind -> in(group, kind));
  }

  public Optional<PowerUse.Verdict> recast(final LivingEntity caster) {
    return kinds.stream().flatMap(kind -> kind.recast(caster).stream()).findFirst();
  }

  public double bloodGift(final LivingEntity caster) {
    return kinds.stream().mapToDouble(kind -> kind.bloodGift(caster)).sum();
  }

  public double cooldownGift(final LivingEntity caster) {
    return kinds.stream()
        .mapToDouble(kind -> kind.cooldownGift(caster))
        .reduce(1.0, (a, b) -> a * b);
  }

  private static boolean in(final PowerGroup group, final PowerKind kind) {
    return kind.group().filter(group::equals).isPresent();
  }

  private static DataResult<SkillPower> oneOfEachGroup(final SkillPower power) {
    final Set<PowerGroup> seen = new HashSet<>();
    return power.kinds().stream()
        .flatMap(kind -> kind.group().stream())
        .filter(group -> !seen.add(group))
        .findFirst()
        .map(group -> DataResult.<SkillPower>error(group::rule))
        .orElseGet(() -> DataResult.success(power));
  }
}
