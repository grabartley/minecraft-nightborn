package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.client.state.GoreLevel;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.RegrowStages;
import com.grahambartley.nightborn.dismember.WoundStage;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class WoundLooks {

  private WoundLooks() {}

  public static Map<WoundLook, Set<BodyPart>> byLook(
      final BodyState body,
      final long now,
      final boolean vampire,
      final RegrowStages stages,
      final GoreLevel gore) {
    final Map<WoundLook, Set<BodyPart>> looks = new EnumMap<>(WoundLook.class);
    for (final BodyPart part : BodyPart.values()) {
      if (body.missing(part)) {
        looks
            .computeIfAbsent(
                WoundLook.of(gore, WoundStage.of(body.parts().get(part), now, vampire, stages)),
                look -> EnumSet.noneOf(BodyPart.class))
            .add(part);
      }
    }
    return looks;
  }
}
