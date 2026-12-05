package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gear.GearTags;
import com.grahambartley.nightborn.mob.CrawlAnimator;
import com.grahambartley.nightborn.mob.HeadlessBody;
import com.grahambartley.nightborn.mob.Hobbling;
import com.grahambartley.nightborn.mob.ShownAction;
import com.grahambartley.nightborn.mob.StrikeHold;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.Arm;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;

public final class HunterAnimator {

  private final CrawlAnimator crawl = new CrawlAnimator();
  private final ShownHunterAction shown = new ShownHunterAction();
  private final ShownAction shownPower = new ShownAction();
  private final StrikeHold strike = new StrikeHold(HunterPose.STRIKE_TICKS);

  public record Cues(
      BooleanSupplier trading,
      BooleanSupplier armed,
      Supplier<HunterAction> action,
      IntSupplier powerSequence,
      Supplier<String> power) {}

  public void tickStrike(final boolean swinging, final int swingTicks) {
    strike.tick(swinging, swingTicks);
  }

  public boolean holdsHead() {
    return crawl.showing();
  }

  public <T extends PathAwareEntity & GeoAnimatable> void register(
      final T hunter, final AnimatableManager.ControllerRegistrar controllers, final Cues cues) {
    controllers.add(
        new AnimationController<>(
            hunter,
            "pose",
            HunterEntity.ANIMATION_BLEND_TICKS,
            state ->
                crawl.play(
                    state,
                    hunter,
                    false,
                    () ->
                        HunterPose.of(
                                HeadlessBody.fallsBeheaded(hunter),
                                strike.striking(),
                                cues.trading().getAsBoolean(),
                                hunter.isSprinting() || hunter.isAttacking(),
                                state.getLimbSwingAmount(),
                                cues.armed().getAsBoolean(),
                                hunter.getMainArm() == Arm.LEFT,
                                hunter.getMainHandStack().isIn(GearTags.SLASH_GRIP))
                            .clip(Hobbling.clip(hunter, state.getLimbSwingAmount())))));
    controllers.add(
        new AnimationController<>(
            hunter,
            "action",
            HunterEntity.ANIMATION_BLEND_TICKS,
            state -> shown.play(state, crawl.showing() ? HunterAction.NONE : cues.action().get())));
    controllers.add(
        new AnimationController<>(
            hunter,
            "power",
            HunterEntity.ANIMATION_BLEND_TICKS,
            state ->
                crawl.showing()
                    ? PlayState.STOP
                    : shownPower.play(state, cues.powerSequence().getAsInt(), cues.power().get())));
  }
}
