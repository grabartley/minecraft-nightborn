package com.grahambartley.nightborn.client.anim;

import com.grahambartley.nightborn.mob.VampirePose;
import com.grahambartley.nightborn.mob.look.VampireRig;
import com.grahambartley.nightborn.render.PlayerRigModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.Arm;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.loading.math.MathValue;

public final class VampireClips {

  static final String BODY = "body";
  static final String ROOT = "root";
  static final String RIGHT_ARM = "right_arm";
  static final String LEFT_ARM = "left_arm";

  private VampireClips() {}

  public static double seconds(final String animation) {
    return clip(animation).map(clip -> clip.length() / OneShot.TICKS_PER_SECOND).orElse(0.0);
  }

  public static List<Double> heaves(final double deeperThan) {
    final List<Double> times = new ArrayList<>();
    final List<Double> degrees = new ArrayList<>();
    clip(VampirePose.VOMIT.animation())
        .flatMap(clip -> bone(clip, BODY))
        .ifPresent(
            body -> {
              double tick = 0.0;
              for (final Keyframe<MathValue> key : body.rotationKeyFrames().xKeyframes()) {
                tick += key.length();
                times.add(tick / OneShot.TICKS_PER_SECOND);
                degrees.add(Math.toDegrees(key.endValue().get()));
              }
            });
    return Heaves.peaks(times, degrees, deeperThan);
  }

  public static FirstPersonSway sway(final String animation, final Arm arm, final double seconds) {
    final double ticks = seconds * OneShot.TICKS_PER_SECOND;
    return clip(animation)
        .flatMap(clip -> bone(clip, arm == Arm.RIGHT ? RIGHT_ARM : LEFT_ARM))
        .map(
            bone ->
                FirstPersonSway.of(
                    ClipTrack.at(bone.rotationKeyFrames().xKeyframes(), ticks),
                    ClipTrack.at(bone.rotationKeyFrames().zKeyframes(), ticks),
                    -ClipTrack.at(bone.positionKeyFrames().zKeyframes(), ticks)))
        .orElse(FirstPersonSway.NONE);
  }

  public static double rootLift(final String animation, final double seconds) {
    return clip(animation)
        .flatMap(clip -> bone(clip, ROOT))
        .map(
            root ->
                ClipTrack.at(
                    root.positionKeyFrames().yKeyframes(), seconds * OneShot.TICKS_PER_SECOND))
        .orElse(0.0);
  }

  private static Optional<Animation> clip(final String animation) {
    return Stream.of(VampireRig.sharedClips(), PlayerRigModel.OWN_CLIPS)
        .map(GeckoLibCache.getBakedAnimations()::get)
        .filter(Objects::nonNull)
        .map(animations -> animations.getAnimation(animation))
        .filter(Objects::nonNull)
        .findFirst();
  }

  private static Optional<BoneAnimation> bone(final Animation clip, final String name) {
    for (final BoneAnimation bone : clip.boneAnimations()) {
      if (name.equals(bone.boneName())) {
        return Optional.of(bone);
      }
    }
    return Optional.empty();
  }
}
