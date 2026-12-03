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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

final class VictimStruggles {

  static final TagKey<EntityType<?>> FEEBLE_PREY =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(Nightborn.MOD_ID, "feeble_prey"));

  private static final Map<UUID, StruggleMeter> METERS = new HashMap<>();

  private VictimStruggles() {}

  record Hold(ServerPlayerEntity vampire, FeedingSession session) {}

  static void register() {
    BiteGrips.register();
    ServerPlayNetworking.registerGlobalReceiver(
        StrugglePayload.ID, (payload, context) -> FeedingSessions.struggle(context.player()));
  }

  static boolean struggles(final LivingEntity victim, final boolean finisher) {
    return StruggleRules.canStruggle(
        finisher,
        BiteQuarry.struggles(victim),
        victim.isSleeping() || MindTies.mesmerised(victim) || Downed.helpless(victim));
  }

  static boolean breaks(final LivingEntity victim, final float roll) {
    final StruggleMeter meter = METERS.get(victim.getUuid());
    return meter != null && StruggleRules.breaks(roll, meter.fill());
  }

  static void tick(
      final MinecraftServer server,
      final Map<LivingEntity, List<Hold>> held,
      final FeedingSettings settings) {
    final Map<UUID, StruggleMeter> stillHeld = new HashMap<>();
    held.forEach(
        (victim, holds) -> {
          final StruggleMeter meter = METERS.getOrDefault(victim.getUuid(), new StruggleMeter());
          stillHeld.put(victim.getUuid(), meter);
          tick(victim, holds, meter, settings);
        });
    METERS.keySet().stream()
        .filter(victim -> !stillHeld.containsKey(victim))
        .forEach(victim -> Victims.find(server, victim).ifPresent(BiteGrips::clear));
    METERS.clear();
    METERS.putAll(stillHeld);
  }

  static void press(
      final ServerPlayerEntity victim, final List<Hold> holds, final FeedingSettings settings) {
    final StruggleMeter meter = METERS.get(victim.getUuid());
    final List<VictimHolders.Holder> holders = holders(holds, settings);
    if (meter != null && struggles(victim, VictimHolders.finisher(holders))) {
      press(victim, holders, meter, settings, victim.getServerWorld().getTime());
    }
  }

  static void clearAll() {
    METERS.clear();
  }

  private static void tick(
      final LivingEntity victim,
      final List<Hold> holds,
      final StruggleMeter meter,
      final FeedingSettings settings) {
    final List<VictimHolders.Holder> holders = holders(holds, settings);
    final boolean struggles = struggles(victim, VictimHolders.finisher(holders));
    if (struggles
        && !(victim instanceof PlayerEntity)
        && StruggleRules.npcPresses(
            victim.getRandom().nextFloat(), settings.npcStrugglePresses())) {
      press(victim, holders, meter, settings, victim.getWorld().getTime());
    }
    meter.grip(VictimHolders.gripPerTick(holders));
    final ServerPlayerEntity lead = leadVampire(holds, holders);
    if (victim instanceof MobEntity mob) {
      mob.getLookControl().lookAt(lead);
    }
    BiteGrips.show(
        victim,
        new BiteGrip(
            lead.getId(), struggles ? StruggleRules.shownPercent(meter.fill()) : 0, struggles));
  }

  private static void press(
      final LivingEntity victim,
      final List<VictimHolders.Holder> holders,
      final StruggleMeter meter,
      final FeedingSettings settings,
      final long now) {
    meter.press(
        now,
        StruggleRules.push(
            settings.strugglePush(),
            StruggleRules.strength(
                victim.getHealth(),
                victim.getMaxHealth(),
                HunterAttributes.value(victim, HunterAttributes.BITE_RESISTANCE),
                GiftAttributes.value(victim, GiftAttributes.BITE_ESCAPE),
                VictimHolders.victimStruggle(holders),
                StruggleRules.feeblePercent(
                    victim.getType().isIn(FEEBLE_PREY), settings.feebleStrugglePercent()))),
        settings.struggleMostPresses());
  }

  private static List<VictimHolders.Holder> holders(
      final List<Hold> holds, final FeedingSettings settings) {
    final List<VictimHolders.Holder> holders = new ArrayList<>();
    for (final Hold hold : holds) {
      holders.add(
          new VictimHolders.Holder(
              hold.vampire().getUuid(),
              hold.session().started(),
              StruggleRules.gripPerTick(
                  settings.gripPerSecond(),
                  settings.stageGripPercent(),
                  StageRanks.of(hold.vampire())),
              VampireAttributes.value(hold.vampire(), VampireAttributes.VICTIM_STRUGGLE),
              hold.session().finisher()));
    }
    return holders;
  }

  private static ServerPlayerEntity leadVampire(
      final List<Hold> holds, final List<VictimHolders.Holder> holders) {
    final UUID lead = VictimHolders.lead(holders).orElseThrow().vampire();
    return holds.stream()
        .map(Hold::vampire)
        .filter(vampire -> vampire.getUuid().equals(lead))
        .findFirst()
        .orElseThrow();
  }
}
