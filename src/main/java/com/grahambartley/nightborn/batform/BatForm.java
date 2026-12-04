package com.grahambartley.nightborn.batform;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.advancement.Milestone;
import com.grahambartley.nightborn.advancement.MilestoneCriterion;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.challenge.DeedKinds;
import com.grahambartley.nightborn.challenge.TravelLog;
import com.grahambartley.nightborn.config.CoreSettings;
import com.grahambartley.nightborn.feeding.FeedingSessions;
import com.grahambartley.nightborn.formview.Forms;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.BatFormPower;
import com.grahambartley.nightborn.skill.Powers;
import com.grahambartley.nightborn.smoke.SmokePoof;
import com.grahambartley.nightborn.sun.DirectSun;
import com.grahambartley.nightborn.village.SuspicionCause;
import com.grahambartley.nightborn.village.VampireSigns;
import com.grahambartley.nightborn.weakened.Weakened;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

public final class BatForm {

  public static final Identifier ID = Identifier.of(Nightborn.MOD_ID, "bat_form");

  public static final AttachmentType<Boolean> TYPE =
      AttachmentRegistry.create(
          ID,
          builder ->
              builder
                  .persistent(Codec.BOOL)
                  .syncWith(PacketCodecs.BOOL.cast(), AttachmentSyncPredicate.all()));

  public static final SoundEvent ENTER_SOUND = sound("power.bat_form.enter");
  public static final SoundEvent LEAVE_SOUND = sound("power.bat_form.leave");

  static final double FLOOR_PROBE = 0.1;

  private static final TravelLog FLIGHTS = new TravelLog(DeedKinds.BAT_FLOWN);

  private BatForm() {}

  public static void register() {
    Forms.register(ID, BatForm::isBat);
    BatFormLimits.register();
    BatHang.register();
    ServerLivingEntityEvents.AFTER_DAMAGE.register(BatForm::afterDamage);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> FLIGHTS.forget(handler.getPlayer().getUuid()));
  }

  private static SoundEvent sound(final String path) {
    final Identifier id = Identifier.of(Nightborn.MOD_ID, path);
    return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
  }

  public static boolean isBat(final Entity entity) {
    return entity.getAttachedOrElse(TYPE, false);
  }

  public static EntityDimensions dimensions() {
    return NightbornMobs.VAMPIRE_BAT.getDimensions();
  }

  public static EntityDimensions dimensions(final Entity entity) {
    return dimensions().scaled(WingedForm.scale(entity));
  }

  public static void enter(final LivingEntity vampire) {
    if (isBat(vampire)) {
      return;
    }
    vampire.stopRiding();
    FeedingSessions.end(vampire);
    Levitation.land(vampire);
    vampire.setAttached(TYPE, true);
    vampire.calculateDimensions();
    if (vampire instanceof ServerPlayerEntity player) {
      stopCreativeFlight(player);
      MilestoneCriterion.reach(player, Milestone.BAT_FORM);
    } else {
      vampire.setNoGravity(true);
    }
    SmokePoof.puff(vampire);
    VampireSigns.shown(vampire, SuspicionCause.SEEN_IN_BAT_FORM);
  }

  public static boolean leave(final LivingEntity vampire) {
    if (!isBat(vampire)) {
      return true;
    }
    final EntityDimensions standing = standingDimensions(vampire);
    final Optional<Vec3d> room =
        standingFeet(vampire, standing)
            .filter(at -> vampire.getWorld().isSpaceEmpty(vampire, standing.getBoxAt(at)));
    if (room.isEmpty()) {
      return false;
    }
    final Vec3d feet = room.get();
    if (BatHang.isHanging(vampire)) {
      BatHang.release(vampire);
    }
    if (!feet.equals(vampire.getPos())) {
      vampire.requestTeleport(feet.x, feet.y, feet.z);
    }
    final boolean winged = WingedForm.on(vampire);
    vampire.removeAttached(TYPE);
    WingedForm.left(vampire);
    vampire.calculateDimensions();
    if (vampire instanceof ServerPlayerEntity player) {
      player.interactionManager.getGameMode().setAbilities(player.getAbilities());
      player.sendAbilitiesUpdate();
    } else {
      vampire.setNoGravity(false);
    }
    SmokePoof.puff(vampire);
    Powers.playEndSound(
        vampire, power -> winged ? power.wingedForm().isPresent() : power.batForm().isPresent());
    return true;
  }

  public static void tick(final LivingEntity vampire, final boolean downed) {
    if (!isBat(vampire)) {
      return;
    }
    final Optional<List<String>> forcing =
        WingedForm.forcedBy(vampire)
            .or(() -> Powers.ownedBatForm(vampire).map(BatFormPower::forcedBy));
    if (BatFormRules.forcedOut(
            DirectSun.on(vampire),
            downed,
            forcing
                .map(forced -> BatFormRules.warded(Weakened.sources(vampire), forced))
                .orElse(false),
            BloodAttachment.get(vampire),
            forcing.isPresent())
        && leave(vampire)) {
      return;
    }
    WingedForm.tick(vampire);
    vampire.fallDistance = 0.0F;
    if (vampire instanceof ServerPlayerEntity player) {
      BatHang.tick(player);
      FLIGHTS.step(player);
    }
  }

  public static BatEffort effort(final LivingEntity vampire) {
    return BatEffort.of(
        isBat(vampire) && !WingedForm.on(vampire),
        BatHang.isHanging(vampire) || perched(vampire),
        vampire.isSprinting());
  }

  private static boolean perched(final LivingEntity vampire) {
    return vampire instanceof PlayerEntity
        && BatFormRules.perched(vampire.isOnGround(), floorBelow(vampire));
  }

  static boolean floorBelow(final LivingEntity vampire) {
    return !vampire
        .getWorld()
        .isSpaceEmpty(vampire, vampire.getBoundingBox().offset(0.0, -FLOOR_PROBE, 0.0));
  }

  private static void stopCreativeFlight(final ServerPlayerEntity player) {
    if (player.getAbilities().flying) {
      player.getAbilities().flying = false;
      player.sendAbilitiesUpdate();
    }
  }

  private static EntityDimensions standingDimensions(final LivingEntity vampire) {
    return vampire instanceof BatShifter shifter
        ? shifter.standingDimensions()
        : PlayerEntity.STANDING_DIMENSIONS.scaled(vampire.getScale());
  }

  private static Optional<Vec3d> standingFeet(
      final LivingEntity vampire, final EntityDimensions standing) {
    final Vec3d bat = vampire.getPos();
    final double batHeight = vampire.getHeight();
    final Box reach = standing.getBoxAt(bat).stretch(0.0, -(standing.height() - batHeight), 0.0);
    double ceiling = Double.POSITIVE_INFINITY;
    double floor = Double.NEGATIVE_INFINITY;
    for (final VoxelShape shape : vampire.getWorld().getBlockCollisions(vampire, reach)) {
      if (shape.getMin(Direction.Axis.Y) >= bat.y + batHeight - BatTurnBack.EPSILON) {
        ceiling = Math.min(ceiling, shape.getMin(Direction.Axis.Y));
      } else if (shape.getMax(Direction.Axis.Y) <= bat.y + BatTurnBack.EPSILON) {
        floor = Math.max(floor, shape.getMax(Direction.Axis.Y));
      }
    }
    return BatTurnBack.feet(
        bat, BatHang.anchor(vampire), batHeight, standing.height(), ceiling, floor);
  }

  private static void afterDamage(
      final LivingEntity entity,
      final DamageSource source,
      final float baseDamageTaken,
      final float damageTaken,
      final boolean blocked) {
    final CoreSettings settings = ServerConfigService.current().core();
    if (isBat(entity) && BatFormRules.heavyHit(damageTaken, settings.batHeavyDamage())) {
      leave(entity);
    }
  }
}
