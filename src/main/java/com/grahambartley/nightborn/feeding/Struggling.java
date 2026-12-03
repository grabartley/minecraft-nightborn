package com.grahambartley.nightborn.feeding;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.accessory.GiftAttributes;
import com.grahambartley.nightborn.age.StageRanks;
import com.grahambartley.nightborn.config.FeedingSettings;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.hunter.HunterAttributes;
import com.grahambartley.nightborn.mind.MindTies;
import com.grahambartley.nightborn.network.StrugglePayload;
import com.grahambartley.nightborn.vampire.VampireAttributes;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

final class Struggling {

  static final TagKey<EntityType<?>> FEEBLE_PREY =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(Nightborn.MOD_ID, "feeble_prey"));

  private Struggling() {}

  static void register() {
    BiteGrips.register();
    ServerPlayNetworking.registerGlobalReceiver(
        StrugglePayload.ID, (payload, context) -> FeedingSessions.struggle(context.player()));
  }

  static boolean struggles(final LivingEntity victim, final FeedingSession session) {
    return StruggleRules.canStruggle(
        session.finisher(),
        BiteQuarry.struggles(victim),
        victim.isSleeping() || MindTies.mesmerised(victim) || Downed.helpless(victim));
  }

  static void tick(
      final LivingEntity vampire,
      final LivingEntity victim,
      final FeedingSession session,
      final FeedingSettings settings,
      final long now) {
    final boolean struggles = struggles(victim, session);
    final StruggleMeter meter = session.meter();
    if (struggles
        && !(victim instanceof PlayerEntity)
        && StruggleRules.npcPresses(
            victim.getRandom().nextFloat(), settings.npcStrugglePresses())) {
      press(vampire, victim, meter, settings, now);
    }
    meter.grip(
        StruggleRules.gripPerTick(
            settings.gripPerSecond(), settings.stageGripPercent(), StageRanks.of(vampire)));
    if (victim instanceof MobEntity mob) {
      mob.getLookControl().lookAt(vampire);
    }
    if (BiteGrips.of(victim).map(grip -> grip.biter() != vampire.getId()).orElse(false)) {
      return;
    }
    BiteGrips.show(
        victim,
        new BiteGrip(
            vampire.getId(), struggles ? StruggleRules.shownPercent(meter.fill()) : 0, struggles));
  }

  static void press(
      final LivingEntity vampire,
      final LivingEntity victim,
      final StruggleMeter meter,
      final FeedingSettings settings,
      final long now) {
    meter.press(
        now,
        StruggleRules.push(settings.strugglePush(), strength(vampire, victim, settings)),
        settings.struggleMostPresses());
  }

  static float strength(
      final LivingEntity vampire, final LivingEntity victim, final FeedingSettings settings) {
    return StruggleRules.strength(
        victim.getHealth(),
        victim.getMaxHealth(),
        HunterAttributes.value(victim, HunterAttributes.BITE_RESISTANCE),
        GiftAttributes.value(victim, GiftAttributes.BITE_ESCAPE),
        VampireAttributes.value(vampire, VampireAttributes.VICTIM_STRUGGLE),
        StruggleRules.feeblePercent(
            victim.getType().isIn(FEEBLE_PREY), settings.feebleStrugglePercent()));
  }
}
