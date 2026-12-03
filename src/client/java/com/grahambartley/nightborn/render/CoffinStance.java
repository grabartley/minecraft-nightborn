package com.grahambartley.nightborn.render;

import com.grahambartley.nightborn.coffin.CoffinLayout;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public final class CoffinStance {

  static final float STOOD_UP_DEGREES = 90.0F;
  private static final float HALF_BLOCK = 0.5F;

  private CoffinStance() {}

  public static void apply(final MatrixStack matrices, final boolean standing) {
    if (!standing) {
      matrices.translate(0.0F, 0.0F, (float) CoffinLayout.LYING_ART_SHIFT);
      return;
    }
    matrices.translate(0.0F, HALF_BLOCK, 0.0F);
    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(STOOD_UP_DEGREES));
    matrices.translate(0.0F, -HALF_BLOCK, 0.0F);
  }
}
