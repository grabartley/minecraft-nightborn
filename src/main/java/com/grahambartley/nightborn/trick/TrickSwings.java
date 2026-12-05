package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.skill.ClipShow;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;

public final class TrickSwings {

  private TrickSwings() {}

  public static void swing(final LivingEntity holder) {
    TrickComponents.stats(holder.getMainHandStack())
        .ifPresent(
            forms ->
                ClipShow.show(
                    holder,
                    TrickClips.swing(
                        forms.clips(),
                        TrickComponents.form(holder.getMainHandStack()),
                        holder.getMainArm() == Arm.RIGHT)));
  }
}
