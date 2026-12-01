package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;

public final class LostPartBones {

  private LostPartBones() {}

  public static void hide(
      final BodyState body,
      @Nullable final GeoBone head,
      @Nullable final GeoBone rightArm,
      @Nullable final GeoBone leftArm,
      @Nullable final GeoBone rightLeg,
      @Nullable final GeoBone leftLeg,
      @Nullable final GeoBone rightBoot,
      @Nullable final GeoBone leftBoot) {
    if (body.whole()) {
      return;
    }
    hideIf(body.missing(BodyPart.HEAD), head);
    hideIf(body.missing(BodyPart.RIGHT_ARM), rightArm);
    hideIf(body.missing(BodyPart.LEFT_ARM), leftArm);
    hideIf(body.missing(BodyPart.RIGHT_LEG), rightLeg, rightBoot);
    hideIf(body.missing(BodyPart.LEFT_LEG), leftLeg, leftBoot);
  }

  private static void hideIf(final boolean lost, final GeoBone... bones) {
    if (!lost) {
      return;
    }
    for (final GeoBone bone : bones) {
      if (bone != null) {
        bone.setHidden(true);
      }
    }
  }
}
