package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class RigBoneRule {

  private RigBoneRule() {}

  public static RigDraw body(final RigBody body, final Set<BodyPart> missing, final String bone) {
    final Optional<Map.Entry<BodyPart, RigPart>> owner = body.owner(bone);
    if (owner.isEmpty()) {
      return RigDraw.ALL;
    }
    final RigPart part = owner.get().getValue();
    final boolean lost = missing.contains(owner.get().getKey());
    if (bone.equals(part.bone())) {
      return lost ? RigDraw.SKIP : RigDraw.ALL;
    }
    if (part.stump().filter(bone::equals).isPresent()) {
      return lost ? RigDraw.ALL : RigDraw.SKIP;
    }
    return RigDraw.SKIP;
  }

  public static RigDraw wound(final RigBody body, final Set<BodyPart> drawn, final String bone) {
    final Optional<Map.Entry<BodyPart, RigPart>> owner = body.owner(bone);
    if (owner.isEmpty()) {
      return RigDraw.CHILDREN;
    }
    final RigPart part = owner.get().getValue();
    final boolean shown = drawn.contains(owner.get().getKey());
    if (bone.equals(part.wound())) {
      return shown ? RigDraw.ALL : RigDraw.SKIP;
    }
    if (bone.equals(part.bone())) {
      return shown ? RigDraw.SKIP : RigDraw.CHILDREN;
    }
    return RigDraw.SKIP;
  }
}
