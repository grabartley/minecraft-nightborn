package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.List;

public final class FirstPersonArm {

  private FirstPersonArm() {}

  public static List<LimbPass> passes(
      final List<LimbPass> silver, final List<LimbPass> regrowing, final BodyPart arm) {
    final List<LimbPass> fitted = on(silver, arm);
    return fitted.isEmpty() ? on(regrowing, arm) : fitted;
  }

  public static boolean showsRegrowing(
      final List<LimbPass> regrowing,
      final BodyPart arm,
      final boolean mainHand,
      final boolean invisible) {
    return mainHand && !invisible && !on(regrowing, arm).isEmpty();
  }

  private static List<LimbPass> on(final List<LimbPass> passes, final BodyPart arm) {
    return passes.stream().filter(pass -> pass.parts().contains(arm)).toList();
  }
}
