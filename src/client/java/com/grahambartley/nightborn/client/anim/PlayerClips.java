package com.grahambartley.nightborn.client.anim;

import com.grahambartley.nightborn.client.feeding.DrainHissFx;
import com.grahambartley.nightborn.client.vomit.VomitFx;
import com.grahambartley.nightborn.coffin.CoffinRise;
import com.grahambartley.nightborn.gear.GearTags;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.gear.HandShot;
import com.grahambartley.nightborn.gear.StakedFall;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.mob.HeadlessBody;
import com.grahambartley.nightborn.mob.HeadlessClip;
import com.grahambartley.nightborn.mob.Hobbling;
import com.grahambartley.nightborn.mob.StrikeHold;
import com.grahambartley.nightborn.mob.VampirePose;
import com.grahambartley.nightborn.movement.SpeedSmoother;
import com.grahambartley.nightborn.network.PlayerCue;
import com.grahambartley.nightborn.network.PlayerCuePayload;
import com.grahambartley.nightborn.network.PowerClipPayload;
import com.grahambartley.nightborn.render.PlayerRigRenderer;
import com.grahambartley.nightborn.sun.SunFire;
import com.grahambartley.nightborn.trick.TrickClips;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.vampire.VisibleState;
import com.grahambartley.nightborn.vampire.VisibleStateAttachment;
import com.grahambartley.nightborn.ward.CrucifixRaise;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

public final class PlayerClips {

  public static final int POWER_BLEND_TICKS = 2;

  private static final double POWER_BLEND_SECONDS = POWER_BLEND_TICKS / OneShot.TICKS_PER_SECOND;

  private static final Map<PlayerEntity, PlayerClipState> STATES = new WeakHashMap<>();
  private static final Map<PlayerEntity, ThrustState> THRUSTS = new WeakHashMap<>();
  private static final Map<PlayerEntity, StrikeHold> REACHES = new WeakHashMap<>();
  private static final Map<PlayerEntity, Long> CRUCIFIXES = new WeakHashMap<>();
  private static final Map<PlayerEntity, SwingStart> TRICK_SWINGS = new WeakHashMap<>();

  private PlayerClips() {}

  public static void register() {
    ClientTickEvents.END_WORLD_TICK.register(
        world ->
            world
                .getPlayers()
                .forEach(
                    player ->
                        state(player)
                            .tick(
                                player.age,
                                Levitation.isLevitating(player),
                                VisibleStateAttachment.get(player).downed(),
                                player.isSprinting(),
                                SpeedSmoother.horizontalSpeed(player))));
    ClientTickEvents.END_WORLD_TICK.register(
        world -> world.getPlayers().forEach(PlayerClips::followSwing));
    ClientTickEvents.END_WORLD_TICK.register(
        world -> world.getPlayers().forEach(PlayerClips::followTrickSwing));
    ClientTickEvents.END_WORLD_TICK.register(
        world -> world.getPlayers().forEach(player -> raiseCrucifix(player, world.getTime())));
    ClientTickEvents.END_WORLD_TICK.register(
        world -> world.getPlayers().forEach(PlayerClips::reloadHandCrossbow));
    ClientPlayNetworking.registerGlobalReceiver(
        PlayerCuePayload.ID,
        (payload, context) ->
            player(context.client(), payload.entityId())
                .ifPresent(player -> cued(player, payload.cue())));
    ClientPlayNetworking.registerGlobalReceiver(
        PowerClipPayload.ID,
        (payload, context) ->
            player(context.client(), payload.entityId())
                .filter(
                    player ->
                        payload.clip().isEmpty() || VampireClips.seconds(payload.clip()) > 0.0)
                .ifPresent(
                    player ->
                        state(player)
                            .power(payload.clip(), player.age, PlayerClips::powerSeconds)));
  }

  public static boolean shown(final PlayerEntity player) {
    return clip(player).isPresent()
        || Hobbling.hobbles(player)
        || HeadlessBody.gropes(player)
        || power(player).isPresent()
        || thrust(player).isPresent();
  }

  public static Optional<VampirePose> thrust(final PlayerEntity player) {
    return showable(player)
        ? thrustState(player).playing(player.age, VampireClips::seconds)
        : Optional.empty();
  }

  public static boolean freshThrust(final PlayerEntity player) {
    return thrustState(player).takeFresh();
  }

  public static Optional<VampirePose> clip(final PlayerEntity player) {
    final VisibleState visible = VisibleStateAttachment.get(player);
    return state(player)
        .clip(
            player.age,
            new PlayerClipState.Situation(
                Levitation.isLevitating(player),
                player.isSprinting(),
                SpeedSmoother.horizontalSpeed(player),
                visible.downed(),
                visible.feeding(),
                visible.isWeakened()
                    && staggersOnFoot(player)
                    && !Hobbling.hobbles(player)
                    && !HeadlessBody.gropes(player),
                CoffinRise.pose(player),
                StakedFall.staked(player) && !player.isAlive(),
                SunFire.burning(player),
                HeadlessBody.headless(player),
                HeadlessBody.fallsBeheaded(player)),
            VampireClips::seconds);
  }

  public static Optional<HeadlessClip> headlessClip(
      final PlayerEntity player, final float limbSwing) {
    return HeadlessBody.clip(player, limbSwing, reach(player).striking());
  }

  public static double levitationSpread(final PlayerEntity player) {
    return state(player).levitationSpread();
  }

  public static Optional<String> power(final PlayerEntity player) {
    return PlayerClipState.upright(player.getPose(), player.hasVehicle())
        ? state(player).powerClip(player.age, PlayerClips::powerSeconds)
        : Optional.empty();
  }

  public static float rootLift(final PlayerEntity player, final float partialTick) {
    final double seconds =
        Math.max(0.0, state(player).powerSeconds(player.age + partialTick) - POWER_BLEND_SECONDS);
    return power(player)
        .map(
            clip ->
                RootLift.blocks(
                    VampireClips.rootLift(clip, seconds), PlayerRigRenderer.VANILLA_PLAYER_SCALE))
        .orElse(0.0F);
  }

  public static boolean freshPower(final PlayerEntity player) {
    return state(player).takeFreshPower();
  }

  public static FirstPersonSway sway(
      final PlayerEntity player, final Arm arm, final float partialTick) {
    if (power(player).isEmpty()) {
      final double seconds = thrustState(player).seconds(player.age + partialTick);
      return thrust(player)
          .filter(pose -> ThrustState.sways(pose, arm))
          .map(
              pose ->
                  VampireClips.sway(pose.animation(), arm, Math.max(0.0, seconds))
                      .scaled(
                          ThrustState.swayWeight(seconds, VampireClips.seconds(pose.animation()))))
          .orElse(FirstPersonSway.NONE);
    }
    final double clipSeconds =
        state(player).powerSeconds(player.age + partialTick) - POWER_BLEND_SECONDS;
    return power(player)
        .map(
            clip ->
                VampireClips.sway(clip, arm, Math.max(0.0, clipSeconds))
                    .scaled(
                        FirstPersonSway.weight(
                            clipSeconds, VampireClips.seconds(clip), POWER_BLEND_SECONDS)))
        .orElse(FirstPersonSway.NONE);
  }

  public static Optional<VampirePose> action(final PlayerEntity player) {
    return PlayerClipState.action(
        clip(player),
        power(player).isPresent(),
        thrust(player).isPresent(),
        Hobbling.hobbles(player),
        HeadlessBody.gropes(player),
        player.handSwinging,
        player.isUsingItem(),
        (player.getActiveHand() == Hand.MAIN_HAND) == (player.getMainArm() == Arm.RIGHT));
  }

  public static boolean showsHeldItems(final PlayerEntity player) {
    return clip(player).map(VampirePose::showsHeldItems).orElse(true);
  }

  public static double vomitingSeconds(final PlayerEntity player, final float partialTick) {
    return state(player).vomitingSeconds(player.age + partialTick);
  }

  private static double powerSeconds(final String clip) {
    return VampireClips.seconds(clip) + POWER_BLEND_SECONDS;
  }

  private static void raiseCrucifix(final PlayerEntity player, final long now) {
    final CrucifixRaise raise = CrucifixRaising.get(player);
    final CrucifixCue.Decision decision =
        CrucifixCue.decide(raise, now, CRUCIFIXES.getOrDefault(player, 0L));
    CRUCIFIXES.put(player, decision.shown());
    switch (decision.act()) {
      case START ->
          state(player)
              .power(
                  CrucifixRaise.clip(raise.offHand(), player.getMainArm() == Arm.LEFT),
                  player.age,
                  PlayerClips::powerSeconds);
      case STOP -> {
        if (power(player).filter(CrucifixCue::owns).isPresent()) {
          state(player).power("", player.age, PlayerClips::powerSeconds);
        }
      }
      case NONE -> {}
    }
  }

  private static void reloadHandCrossbow(final PlayerEntity player) {
    final Optional<String> wanted =
        HandCrossbowItem.reloading(player)
            ? Optional.of(
                HandShot.clip(
                    HandCrossbowItem.RELOAD,
                    HandCrossbowItem.rightArm(player, player.getActiveHand())))
            : Optional.empty();
    switch (HandCrossbowCue.decide(wanted, power(player).orElse(""))) {
      case START ->
          state(player).power(wanted.orElseThrow(), player.age, PlayerClips::powerSeconds);
      case STOP -> state(player).power("", player.age, PlayerClips::powerSeconds);
      case NONE -> {}
    }
  }

  private static void followSwing(final PlayerEntity player) {
    reach(player).tick(player.handSwinging, player.handSwingTicks);
    final Hand hand = ThrustState.swingingHand(player.preferredHand);
    thrustState(player)
        .swing(
            player.handSwinging,
            player.handSwingTicks,
            ThrustState.Swing.of(
                player.getStackInHand(hand).isIn(GearTags.REVERSE_GRIP),
                player.getStackInHand(hand).isIn(GearTags.SLASH_GRIP)),
            ThrustState.swingsRightArm(hand, player.getMainArm()),
            showable(player),
            player.age,
            VampireClips::seconds);
  }

  private static void followTrickSwing(final PlayerEntity player) {
    final boolean started =
        TRICK_SWINGS
            .computeIfAbsent(player, ignored -> new SwingStart())
            .started(
                player.handSwinging && player.preferredHand != Hand.OFF_HAND,
                player.handSwingTicks);
    if (!started || !showable(player)) {
      return;
    }
    TrickComponents.stats(player.getMainHandStack())
        .ifPresent(
            forms ->
                state(player)
                    .power(
                        TrickClips.swing(
                            forms.clips(),
                            TrickComponents.form(player.getMainHandStack()),
                            player.getMainArm() == Arm.RIGHT),
                        player.age,
                        PlayerClips::powerSeconds));
  }

  private static boolean showable(final PlayerEntity player) {
    return ThrustState.showable(
        clip(player),
        power(player).isPresent(),
        PlayerClipState.upright(player.getPose(), player.hasVehicle()));
  }

  private static Optional<PlayerEntity> player(final MinecraftClient client, final int entityId) {
    final Entity entity = client.world == null ? null : client.world.getEntityById(entityId);
    return entity instanceof PlayerEntity player ? Optional.of(player) : Optional.empty();
  }

  private static boolean staggersOnFoot(final PlayerEntity player) {
    return WeakenedStoop.onFoot(
        player.getPose(), player.isOnGround(), player.hasVehicle(), player.isUsingItem());
  }

  private static void cued(final PlayerEntity player, final PlayerCue cue) {
    switch (cue) {
      case VOMIT -> {
        state(player).vomit(player.age);
        VomitFx.started(player);
      }
      case DRAIN -> {
        state(player).drain(player.age);
        DrainHissFx.hiss(player);
      }
      case FINISHER -> {
        state(player).finisher(player.age);
        DrainHissFx.hiss(player);
      }
      default -> cue.gesture().ifPresent(pose -> state(player).gesture(pose, player.age));
    }
  }

  private static StrikeHold reach(final PlayerEntity player) {
    return REACHES.computeIfAbsent(player, ignored -> new StrikeHold(HeadlessClip.REACH_TICKS));
  }

  private static ThrustState thrustState(final PlayerEntity player) {
    return THRUSTS.computeIfAbsent(player, ignored -> new ThrustState());
  }

  private static PlayerClipState state(final PlayerEntity player) {
    return STATES.computeIfAbsent(player, ignored -> new PlayerClipState());
  }
}
