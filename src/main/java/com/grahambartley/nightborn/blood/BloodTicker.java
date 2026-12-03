package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.accessory.GiftAttributes;
import com.grahambartley.nightborn.accessory.WornStores;
import com.grahambartley.nightborn.age.AgeAttachment;
import com.grahambartley.nightborn.age.AgeGifts;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.clothing.WornAttributes;
import com.grahambartley.nightborn.coffin.CoffinSleepers;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.dismember.Regrowth;
import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedState;
import com.grahambartley.nightborn.feeding.BiteGrips;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.mixin.DamageTrackerAccessor;
import com.grahambartley.nightborn.sun.SunFire;
import com.grahambartley.nightborn.vampire.VampireAttributes;
import com.grahambartley.nightborn.weakened.Weakened;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;

public final class BloodTicker {

  static final float PINNED_SATURATION = 5.0F;
  static final int STARVING_SOURCE_TICKS = 2;

  private BloodTicker() {}

  public static void tick(
      final PlayerEntity vampire, final HungerManager hunger, final NightbornConfig config) {
    hunger.setExhaustion(
        metabolise(
            vampire,
            hunger.getExhaustion(),
            AgeGifts.drainSeconds(
                config.blood().restingDrainSeconds(),
                AgeAttachment.get(vampire).rank(),
                config.age().stageDrainSlower()),
            config));
    hunger.setFoodLevel(BloodAttachment.FULL);
    hunger.setSaturationLevel(PINNED_SATURATION);
  }

  public static float metabolise(
      final LivingEntity vampire,
      final float exhaustion,
      final int drainSeconds,
      final NightbornConfig config) {
    final DownedState downed = Downed.state(vampire);
    final double drainRate = WornAttributes.value(vampire, WornAttributes.BLOOD_DRAIN);
    final double healingSpeed = VampireAttributes.value(vampire, VampireAttributes.HEALING_SPEED);
    final BloodMetabolism.Outcome outcome =
        BloodMetabolism.tick(
            new BloodMetabolism.State(
                BloodAttachment.get(vampire),
                exhaustion,
                vampire.getHealth(),
                vampire.getMaxHealth(),
                vampire.getWorld().getDifficulty(),
                BloodMetabolism.mayHeal(
                    vampire.getWorld().getGameRules().getBoolean(GameRules.NATURAL_REGENERATION),
                    downed != null && downed.isDowned(),
                    Wounds.bleeding(vampire),
                    SunFire.burning(vampire),
                    BiteGrips.of(vampire).isPresent(),
                    recentlyHurt(vampire, config)),
                BloodMetabolism.atRate(
                    BloodMetabolism.flightDrainSeconds(
                        BatForm.effort(vampire), Levitation.isLevitating(vampire), config.core()),
                    BloodMetabolism.flightRate(
                        BatForm.effort(vampire),
                        Levitation.isLevitating(vampire),
                        drainRate,
                        GiftAttributes.value(vampire, GiftAttributes.LEVITATION_DRAIN))),
                vampire.age,
                healingSpeed,
                CoffinSleepers.inCoffin(vampire)),
            BloodMetabolism.atRate(drainSeconds, drainRate),
            HealPace.Paces.of(config.blood()));
    BloodAttachment.set(vampire, outcome.blood());
    if (outcome.heals()) {
      vampire.heal(1.0F);
    }
    Regrowth.tick(vampire, outcome.mends(), healingSpeed);
    starve(vampire, outcome.blood(), config);
    return outcome.exhaustion();
  }

  private static boolean recentlyHurt(final LivingEntity vampire, final NightbornConfig config) {
    return HealPace.paused(
        vampire.age
            - ((DamageTrackerAccessor) vampire.getDamageTracker()).nightborn$ageOnLastDamage(),
        config.blood().healPauseSeconds());
  }

  private static void starve(
      final LivingEntity vampire, final int blood, final NightbornConfig config) {
    final int left =
        blood <= 0
                && vampire instanceof ServerPlayerEntity player
                && WornStores.drinkWhenDry(player)
            ? BloodAttachment.get(vampire)
            : blood;
    final Starvation.Outcome starving =
        Starvation.tick(
            StarvingAttachment.get(vampire),
            left,
            vampire.getHealth(),
            vampire.getWorld().getDifficulty() == Difficulty.PEACEFUL,
            config.blood());
    StarvingAttachment.set(vampire, starving.ticks());
    Weakened.set(vampire, Starvation.SOURCE, starving.weakness(), STARVING_SOURCE_TICKS);
    if (starving.hurt() > 0.0F) {
      vampire.damage(vampire.getDamageSources().starve(), starving.hurt());
    }
  }
}
