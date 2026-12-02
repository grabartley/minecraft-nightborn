package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.HandRules;
import com.grahambartley.nightborn.dismember.Handedness;
import com.grahambartley.nightborn.mob.CrawlAnimator;
import com.grahambartley.nightborn.mob.Hobbling;
import com.grahambartley.nightborn.mob.ShownAction;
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

  public record Cues(
      BooleanSupplier trading,
      BooleanSupplier armed,
      Supplier<HunterAction> action,
      IntSupplier powerSequence,
      Supplier<String> power) {}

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
                                hunter.handSwinging,
                                cues.trading().getAsBoolean(),
                                hunter.isSprinting() || hunter.isAttacking(),
                                state.getLimbSwingAmount(),
                                cues.armed().getAsBoolean(),
                                HandRules.mainArm(
                                        Handedness.natural(hunter), Dismemberment.state(hunter))
                                    == Arm.LEFT)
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
