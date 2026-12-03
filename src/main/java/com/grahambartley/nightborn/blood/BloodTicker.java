package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.accessory.GiftAttributes;
import com.grahambartley.nightborn.accessory.WornStores;
import com.grahambartley.nightborn.age.AgeGifts;
import com.grahambartley.nightborn.age.StageRanks;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.clothing.WornAttributes;
import com.grahambartley.nightborn.coffin.CoffinSleepers;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.dismember.Regrowth;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.VampireAttributes;
import com.grahambartley.nightborn.weakened.Weakened;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.Difficulty;

public final class BloodTicker {

  static final float PINNED_SATURATION = 5.0F;
  static final int STARVING_SOURCE_TICKS = 2;

  private BloodTicker() {}

  public static void tick(
      final PlayerEntity vampire, final HungerManager hunger, final NightbornConfig config) {
    hunger.setExhaustion(
        metabolise(vampire, hunger.getExhaustion(), config.blood().restingDrainSeconds(), config));
    hunger.setFoodLevel(BloodAttachment.FULL);
    hunger.setSaturationLevel(PINNED_SATURATION);
  }

  public static float metabolise(
      final LivingEntity vampire,
      final float exhaustion,
      final int drainSeconds,
      final NightbornConfig config) {
    final double drainRate = drainRate(vampire, config);
    final double healingSpeed = VampireAttributes.value(vampire, VampireAttributes.HEALING_SPEED);
    final BloodMetabolism.Outcome outcome =
        BloodMetabolism.tick(
            new BloodMetabolism.State(
                BloodAttachment.get(vampire),
                exhaustion,
                vampire.getHealth(),
                vampire.getMaxHealth(),
                vampire.getWorld().getDifficulty(),
                HealGate.open(vampire, config.blood().healPauseSeconds()),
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

  public static double drainRate(final LivingEntity vampire, final NightbornConfig config) {
    return WornAttributes.value(vampire, WornAttributes.BLOOD_DRAIN)
        * AgeGifts.drainShare(StageRanks.of(vampire), config.age().stageDrainSlower());
  }

  public static float actionCost(final LivingEntity vampire, final float exhaustion) {
    final NightbornConfig config = ServerConfigService.current();
    return BloodMetabolism.actionCost(
        exhaustion, config.blood().actionDrainPercent(), drainRate(vampire, config));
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
