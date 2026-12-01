package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.client.state.ClientStateService;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.object.GeoBone;

public final class WoundedRigs {

  private static Set<BodyPart> woundParts = null;

  private WoundedRigs() {}

  public static RigDraw draw(final LivingEntity entity, final Identifier geo, final GeoBone bone) {
    final RigBody body = RigBodies.of(geo);
    if (woundParts != null) {
      return RigBoneRule.wound(body, woundParts, bone.getName());
    }
    return RigBoneRule.body(body, missing(entity), bone.getName());
  }

  public static boolean drawsCubes(
      final LivingEntity entity, final Identifier geo, final GeoBone bone) {
    return draw(entity, geo, bone).cubes();
  }

  public static Set<BodyPart> missing(final LivingEntity entity) {
    if (entity == null) {
      return Set.of();
    }
    final BodyState body = Dismemberment.state(entity);
    if (body.whole()) {
      return Set.of();
    }
    return Arrays.stream(BodyPart.values())
        .filter(body::missing)
        .collect(Collectors.toCollection(() -> EnumSet.noneOf(BodyPart.class)));
  }

  public static Map<WoundLook, Set<BodyPart>> looks(final LivingEntity entity) {
    if (entity == null || Dismemberment.state(entity).whole()) {
      return Map.of();
    }
    return WoundLooks.byLook(
        Dismemberment.state(entity),
        entity.getWorld().getTime(),
        Vampires.isVampire(entity),
        ClientStateService.current().gore());
  }

  public static void inWoundPass(final Set<BodyPart> parts, final Runnable draw) {
    woundParts = parts;
    try {
      draw.run();
    } finally {
      woundParts = null;
    }
  }
}
