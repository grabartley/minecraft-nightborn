package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.accessory.GiftAttributes;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.batform.BatFormPower;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.faction.GuildMembership;
import com.grahambartley.nightborn.network.UsePowerPayload;
import com.grahambartley.nightborn.vampire.VampireAttributes;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class Powers {

  private Powers() {}

  public static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        UsePowerPayload.ID,
        (payload, context) -> use(context.player(), payload.slot(), payload.heading()));
  }

  public static PowerUse.Verdict use(final ServerPlayerEntity player, final int slot) {
    return use(player, slot, PowerHeading.NONE);
  }

  public static PowerUse.Verdict use(
      final ServerPlayerEntity player, final int slot, final PowerHeading heading) {
    if (player.isSpectator() || !player.isAlive() || !GuildMembership.sided(player)) {
      return PowerUse.Verdict.NO_POWER;
    }
    final Registry<Skill> skills =
        Skills.skills(player.getServerWorld().getRegistryManager()).orElse(null);
    final PowerLayout bar = PowerBar.layout(skills, SkillAttachment.owned(player));
    final PowerUse.Verdict verdict = cast(player, bar.at(slot).orElse(null), heading);
    if (verdict != PowerUse.Verdict.READY && verdict != PowerUse.Verdict.NO_POWER) {
      player.sendMessage(Text.translatable(verdict.translationKey()), true);
    }
    return verdict;
  }

  public static Optional<SkillPower> power(
      final LivingEntity caster, @Nullable final Identifier id) {
    if (id == null || !SkillAttachment.owned(caster).owns(id)) {
      return Optional.empty();
    }
    return Skills.skills(caster.getWorld().getRegistryManager())
        .map(registry -> registry.get(id))
        .flatMap(Skill::power);
  }

  @Nullable
  public static LivingEntity foe(final LivingEntity caster) {
    return caster instanceof MobEntity mob ? mob.getTarget() : caster.getAttacking();
  }

  public static int cooldownTicks(
      final LivingEntity caster, @Nullable final Identifier id, final SkillPower power) {
    if (FreePowers.free(caster, id)) {
      return 0;
    }
    final List<PowerGift> gifts = SkillPowerGifts.forPower(caster, id);
    return PowerCooldowns.shortened(
        power.cooldownTicks(),
        PowerGifts.cooldown(
            VampireAttributes.value(caster, VampireAttributes.POWER_COOLDOWN),
            power.has(TrackPower.class),
            GiftAttributes.value(caster, GiftAttributes.TRACKING_COOLDOWN),
            PowerGifts.cooldownCut(gifts)));
  }

  public static int bloodCost(
      final LivingEntity caster, @Nullable final Identifier id, final SkillPower power) {
    if (FreePowers.free(caster, id)) {
      return 0;
    }
    return PowerGifts.blood(
        power.blood(),
        power.has(BatFormPower.class),
        GiftAttributes.value(caster, GiftAttributes.BAT_FORM_COST),
        PowerGifts.bloodCut(SkillPowerGifts.forPower(caster, id)));
  }

  public static <P extends PowerKind> Optional<P> ownedKind(
      final LivingEntity caster, final Class<P> type) {
    return owned(caster, type).flatMap(power -> power.kind(type));
  }

  public static void playEndSound(
      final LivingEntity caster, final Class<? extends PowerKind> type) {
    owned(caster, type).flatMap(SkillPower::endSound).ifPresent(sound -> sound.play(caster));
  }

  private static Optional<SkillPower> owned(
      final LivingEntity caster, final Class<? extends PowerKind> type) {
    return SkillAttachment.owned(caster).ownedInOrder().stream()
        .map(id -> power(caster, id))
        .flatMap(Optional::stream)
        .filter(power -> power.has(type))
        .findFirst();
  }

  public static PowerUse.Verdict check(final LivingEntity caster, @Nullable final Identifier id) {
    return check(caster, id, power(caster, id));
  }

  public static PowerUse.Verdict check(
      final LivingEntity caster, final Identifier id, final Optional<SkillPower> power) {
    return check(caster, id, power, CastAim.OWN_TARGET);
  }

  public static PowerUse.Verdict check(
      final LivingEntity caster,
      final Identifier id,
      final Optional<SkillPower> power,
      final CastAim cast) {
    return power
        .map(owned -> new PowerAttempt(caster, id, owned, PowerHeading.NONE, cast))
        .map(attempt -> PowerUse.aim(attempt).verdict())
        .orElse(PowerUse.Verdict.NO_POWER);
  }

  public static PowerUse.Verdict cast(final LivingEntity caster, @Nullable final Identifier id) {
    return cast(caster, id, PowerHeading.NONE);
  }

  public static PowerUse.Verdict cast(
      final LivingEntity caster, @Nullable final Identifier id, final PowerHeading heading) {
    return cast(caster, id, heading, CastAim.OWN_TARGET, true);
  }

  public static PowerUse.Verdict cast(
      final LivingEntity caster, @Nullable final Identifier id, final CastAim cast) {
    return cast(caster, id, PowerHeading.NONE, cast, true);
  }

  public static PowerUse.Verdict castUnderOwnClip(
      final LivingEntity caster, @Nullable final Identifier id) {
    return cast(caster, id, PowerHeading.NONE, CastAim.OWN_TARGET, false);
  }

  private static PowerUse.Verdict cast(
      final LivingEntity caster,
      @Nullable final Identifier id,
      final PowerHeading heading,
      final CastAim cast,
      final boolean showsClip) {
    final SkillPower power = power(caster, id).orElse(null);
    if (power == null) {
      return PowerUse.Verdict.NO_POWER;
    }
    if (BatForm.isBat(caster) && !WingedForm.on(caster) && power.has(BatFormPower.class)) {
      return BatForm.leave(caster) ? PowerUse.Verdict.READY : PowerUse.Verdict.CRAMPED;
    }
    final PowerAttempt attempt = new PowerAttempt(caster, id, power, heading, cast);
    final PowerAim aim = PowerUse.aim(attempt);
    if (aim.verdict() != PowerUse.Verdict.READY) {
      return aim.verdict();
    }
    final int blood = bloodCost(caster, id, power);
    if (blood > 0) {
      BloodAttachment.set(caster, BloodAttachment.get(caster) - blood);
    }
    PowerCooldownAttachment.set(
        caster,
        PowerCooldownAttachment.get(caster)
            .start(id, attempt.now(), cooldownTicks(caster, id, power)));
    PowerCasts.apply(attempt, aim, showsClip);
    PowerCastEvents.CAST.invoker().cast(caster, id);
    return aim.verdict();
  }
}
