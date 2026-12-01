package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.client.state.ClientStateService;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.RegrowStageData;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.object.GeoBone;

public final class WoundedRigs {

  private static Set<BodyPart> woundParts = null;
  private static Set<BodyPart> silverParts = null;

  private WoundedRigs() {}

  public static RigDraw draw(final LivingEntity entity, final Identifier geo, final GeoBone bone) {
    final RigBody body = RigBodies.of(geo);
    if (woundParts != null) {
      return RigBoneRule.wound(body, woundParts, bone.getName());
    }
    if (silverParts != null) {
      return RigBoneRule.silver(body, silverParts, bone.getName());
    }
    return RigBoneRule.body(body, missing(entity), replaced(entity), bone.getName());
  }

  public static boolean drawsSilver(
      final Identifier geo,
      final GeoBone bone,
      final MatrixStack stack,
      final VertexConsumer buffer,
      final int light,
      final int overlay) {
    if (silverParts == null) {
      return false;
    }
    RigBodies.of(geo)
        .owner(bone.getName())
        .flatMap(owner -> SilverLimbModel.bone(owner.getValue().silverBone(owner.getKey())))
        .ifPresent(silver -> SilverLimbModel.drawAt(stack, bone, silver, buffer, light, overlay));
    return true;
  }

  public static boolean drawsCubes(
      final LivingEntity entity, final Identifier geo, final GeoBone bone) {
    return draw(entity, geo, bone).cubes();
  }

  public static Set<BodyPart> missing(final LivingEntity entity) {
    return entity == null ? Set.of() : Dismemberment.state(entity).missingParts();
  }

  public static Set<BodyPart> replaced(final LivingEntity entity) {
    return entity == null ? Set.of() : Dismemberment.state(entity).replacedParts();
  }

  public static Map<WoundLook, Set<BodyPart>> looks(final LivingEntity entity) {
    final BodyState body = entity == null ? BodyState.WHOLE : Dismemberment.state(entity);
    if (body.whole()) {
      return Map.of();
    }
    return WoundLooks.byLook(
        body,
        entity.getWorld().getTime(),
        Vampires.isVampire(entity),
        RegrowStageData.stages(entity.getWorld().getRegistryManager()),
        ClientStateService.current().gore());
  }

  public static void inSilverPass(final Set<BodyPart> parts, final Runnable draw) {
    silverParts = parts;
    try {
      draw.run();
    } finally {
      silverParts = null;
    }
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
