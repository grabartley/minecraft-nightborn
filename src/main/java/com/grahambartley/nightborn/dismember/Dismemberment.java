package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.config.DismembermentSettings;
import com.grahambartley.nightborn.fight.Blow;
import com.grahambartley.nightborn.fight.BlowReading;
import com.grahambartley.nightborn.gore.Gore;
import com.grahambartley.nightborn.gore.GoreEvents;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.PowerReach;
import com.grahambartley.nightborn.vampire.Vampires;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class Dismemberment {

  public static final AttachmentType<BodyState> TYPE =
      AttachmentRegistry.create(
          Identifier.of(Nightborn.MOD_ID, "body"),
          builder ->
              builder
                  .persistent(BodyState.CODEC)
                  .syncWith(BodyState.PACKET_CODEC, AttachmentSyncPredicate.all()));

  static final SoundEvent CUT_SOUND = SoundEvents.ENTITY_SLIME_SQUISH;
  static final float CUT_PITCH = 0.5F;

  private Dismemberment() {}

  public static void register() {
    BodyZoneData.register();
    BodyRuleData.register();
    WoundSearing.register();
    LimbCostData.register();
    RegrowStageData.register();
    SilverLimbData.register();
    SilverLimbs.register();
    LimbMoments.register();
    HandLimits.register();
    Headless.register();
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, base, taken, blocked) -> {
          if (!blocked && taken > 0.0F) {
            onHit(entity, source, BlowReading.read(source, entity), taken);
          }
        });
    ServerLivingEntityEvents.ALLOW_DEATH.register(
        (entity, source, amount) -> {
          if (!Vampires.isVampire(entity)) {
            Beheading.onFatalBlow(entity, source, amount);
          }
          return true;
        });
    ServerPlayerEvents.COPY_FROM.register(
        (oldPlayer, newPlayer, alive) -> {
          if (!alive) {
            keep(newPlayer, state(oldPlayer).afterDeath());
          }
        });
  }

  public static BodyState state(final LivingEntity entity) {
    return entity.getAttachedOrElse(TYPE, BodyState.WHOLE);
  }

  public static boolean missing(final LivingEntity entity, final BodyPart part) {
    return state(entity).missing(part);
  }

  public static void onHit(
      final LivingEntity victim, final DamageSource source, final Blow blow, final float taken) {
    if (victim.getWorld().isClient()) {
      return;
    }
    final DismembermentSettings settings = ServerConfigService.current().dismemberment();
    final DynamicRegistryManager registries = victim.getWorld().getRegistryManager();
    final BodyState body = state(victim);
    final long now = victim.getWorld().getTime();
    final SeverRules.Victim facts =
        new SeverRules.Victim(
            BodyRuleData.rule(registries, victim.getType()),
            victim instanceof PlayerEntity,
            victim.getMaxHealth(),
            victim.getHealth(),
            Holds.staggered(victim),
            body.cutRecently(now, SeverRules.CUT_COOLDOWN_TICKS));
    if (!SeverRules.severs(
        settings,
        facts,
        blow,
        source.getAttacker() instanceof PlayerEntity,
        PowerReach.pvp(victim),
        taken,
        victim.getRandom().nextDouble())) {
      return;
    }
    final BodyZones zones = BodyZoneData.zones(registries);
    SeverRules.part(BlowAim.aimed(victim, source, zones, victim.getRandom()), body, zones)
        .ifPresent(part -> sever(victim, part, GoreEvents.sprayYaw(victim, source)));
  }

  public static void sever(final LivingEntity victim, final BodyPart part) {
    sever(victim, part, Float.NaN);
  }

  static void sever(final LivingEntity victim, final BodyPart part, final float yaw) {
    final BodyState before = state(victim);
    final boolean silver = before.replaced(part);
    victim.setAttached(
        TYPE,
        before.cut(
            part,
            victim.getWorld().getTime(),
            silver
                ? 0
                : BleedRules.bleedTicks(
                    ServerConfigService.current().dismemberment(), Vampires.isVampire(victim))));
    LostHands.onCut(victim, before, part);
    LimbPenalties.apply(victim);
    if (silver) {
      SilverLimbs.shed(victim, part);
      return;
    }
    GoreEvents.spray(victim, Gore.SEVER, yaw);
    victim
        .getWorld()
        .playSound(
            null, victim.getBlockPos(), CUT_SOUND, victim.getSoundCategory(), 1.0F, CUT_PITCH);
  }

  public static void restore(final LivingEntity entity) {
    entity.removeAttached(TYPE);
    LimbPenalties.apply(entity);
  }

  public static void heal(final LivingEntity entity, final BodyPart part) {
    keep(entity, state(entity).heal(part));
  }

  public static void tick(final LivingEntity entity) {
    if (entity.hasAttached(TYPE)) {
      LostHands.tick(entity);
      LimbPenalties.apply(entity);
    }
  }

  static void keep(final LivingEntity entity, final BodyState body) {
    if (body.whole() && !body.gashed(entity.getWorld().getTime())) {
      entity.removeAttached(TYPE);
    } else {
      entity.setAttached(TYPE, body);
    }
    LimbPenalties.apply(entity);
  }
}
