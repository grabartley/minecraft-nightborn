package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.VampireBane;
import com.grahambartley.nightborn.network.TakeOffLimbPayload;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class SilverLimbs {

  static final SoundEvent FIT_SOUND = SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value();
  static final SoundEvent SHED_SOUND = SoundEvents.ENTITY_IRON_GOLEM_DAMAGE;
  static final float SHED_PITCH = 1.4F;
  static final String TAKEN_OFF = "message.nightborn.silver_limb.taken_off";

  private SilverLimbs() {}

  static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        TakeOffLimbPayload.ID, (payload, context) -> startTakeOff(context.player()));
  }

  public static Optional<BodyPart> fits(final LivingEntity entity, final LimbKind kind) {
    return SilverFit.fits(
        Dismemberment.state(entity),
        kind,
        Handedness.natural(entity),
        entity.getWorld().getTime(),
        Vampires.isVampire(entity));
  }

  public static Optional<BodyPart> fit(final LivingEntity entity, final LimbKind kind) {
    final BodyState body = Dismemberment.state(entity);
    final long now = entity.getWorld().getTime();
    final Optional<BodyPart> part = fits(entity, kind);
    part.ifPresent(
        fitted -> {
          Dismemberment.keep(entity, body.fit(fitted, now));
          sound(entity, FIT_SOUND, 1.0F);
        });
    return part;
  }

  public static Optional<BodyPart> startFit(final PlayerEntity player, final LimbKind kind) {
    final Optional<BodyPart> part = fits(player, kind);
    part.ifPresent(
        fitted -> LimbMoments.begin(player, LimbClip.FIT, fitted, () -> fitFromPack(player, kind)));
    return part;
  }

  static void fitFromPack(final PlayerEntity player, final LimbKind kind) {
    final Item limb = item(kind).getItem();
    final boolean free = player.isInCreativeMode();
    if (!free && player.getInventory().count(limb) == 0) {
      return;
    }
    fit(player, kind)
        .filter(fitted -> !free)
        .ifPresent(
            fitted ->
                player
                    .getInventory()
                    .remove(
                        stack -> stack.isOf(limb),
                        1,
                        player.playerScreenHandler.getCraftingInput()));
  }

  public static void startTakeOff(final PlayerEntity player) {
    SilverFit.takesOff(Dismemberment.state(player), Handedness.natural(player))
        .ifPresent(
            part -> LimbMoments.begin(player, LimbClip.TAKE_OFF, part, () -> takeOff(player)));
  }

  public static Optional<BodyPart> takeOff(final PlayerEntity player) {
    final BodyState body = Dismemberment.state(player);
    final Optional<BodyPart> part = SilverFit.takesOff(body, Handedness.natural(player));
    part.ifPresent(
        off -> {
          Dismemberment.keep(player, body.takeOff(off, player.getWorld().getTime()));
          player.getInventory().offerOrDrop(item(off));
          player.sendMessage(Text.translatable(TAKEN_OFF), true);
          sound(player, FIT_SOUND, 1.0F);
        });
    return part;
  }

  public static void onTurned(final LivingEntity entity) {
    final BodyState body = Dismemberment.state(entity);
    if (body.replacedParts().isEmpty()) {
      return;
    }
    BodyState next = body;
    for (final BodyPart part : body.replacedParts()) {
      next = next.takeOff(part, entity.getWorld().getTime());
      entity.dropStack(item(part));
    }
    Dismemberment.keep(entity, next);
  }

  public static void atCamp(
      final LivingEntity mob, final Supplier<Optional<BlockPos>> camp, final int reach) {
    final BodyState body = Dismemberment.state(mob);
    if (LimbMoments.busy(mob)
        || body.missingParts().isEmpty()
        || camp.get().filter(home -> home.isWithinDistance(mob.getPos(), reach)).isEmpty()) {
      return;
    }
    final long now = mob.getWorld().getTime();
    final List<BodyPart> fitted =
        SilverFit.campFitted(
            body,
            now,
            SilverLimbData.terms(mob.getWorld().getRegistryManager()).campFitChance(),
            mob.getUuid().getLeastSignificantBits());
    if (fitted.isEmpty()) {
      return;
    }
    LimbMoments.begin(mob, LimbClip.FIT, fitted.getFirst(), () -> fitAll(mob, fitted));
  }

  private static void fitAll(final LivingEntity mob, final List<BodyPart> parts) {
    final long now = mob.getWorld().getTime();
    BodyState next = Dismemberment.state(mob);
    for (final BodyPart part : parts) {
      if (SilverFit.closedWound(next, part, now)) {
        next = next.fit(part, now);
      }
    }
    Dismemberment.keep(mob, next);
    sound(mob, FIT_SOUND, 1.0F);
  }

  public static void atMuster(final LivingEntity mob, final Optional<Identifier> rank) {
    SilverFit.veteranLimb(
            SilverLimbData.terms(mob.getWorld().getRegistryManager()).spawnChance(rank),
            mob.getRandom().nextDouble(),
            mob.getRandom().nextDouble())
        .ifPresent(
            part ->
                Dismemberment.keep(
                    mob, Dismemberment.state(mob).fit(part, mob.getWorld().getTime())));
  }

  public static boolean strikesWithSilver(final Entity attacker) {
    return attacker instanceof LivingEntity living
        && SilverFit.silverStrike(Dismemberment.state(living), Handedness.natural(living));
  }

  public static float strikeBonus(
      final DamageSource source, final ItemStack weapon, final Entity target) {
    if (!VampireBane.meleeBlow(source)
        || !(target instanceof LivingEntity victim)
        || !(source.getAttacker() instanceof LivingEntity attacker)) {
      return 0.0F;
    }
    return SilverArmStrike.bonus(
        Vampires.isVampire(victim),
        strikesWithSilver(attacker),
        weapon.isIn(VampireBane.SILVER_WEAPONS),
        ServerConfigService.current().gear().silverDamage(),
        SilverLimbData.terms(attacker.getWorld().getRegistryManager()).strikeBonus());
  }

  static void shed(final LivingEntity entity, final BodyPart part) {
    entity.dropStack(item(part));
    sound(entity, SHED_SOUND, SHED_PITCH);
  }

  public static ItemStack item(final BodyPart part) {
    return LimbKind.of(part).map(SilverLimbs::item).orElse(ItemStack.EMPTY);
  }

  public static ItemStack item(final LimbKind kind) {
    return new ItemStack(kind == LimbKind.ARM ? GearItems.SILVER_ARM : GearItems.SILVER_LEG);
  }

  private static void sound(final LivingEntity entity, final SoundEvent sound, final float pitch) {
    entity
        .getWorld()
        .playSound(null, entity.getBlockPos(), sound, entity.getSoundCategory(), 1.0F, pitch);
  }
}
