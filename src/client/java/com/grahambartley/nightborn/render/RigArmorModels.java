package com.grahambartley.nightborn.render;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

final class RigArmorModels {

  static final String LEFT = "left";
  static final int LEG_U = 0;
  static final int LEG_V = 16;
  static final int HALF_LEG = 6;
  static final float LEG_WIDTH = 4.0F;
  static final float INNER_LEG_DILATION = 0.4F;
  static final float OUTER_LEG_DILATION = 0.9F;
  static final float ARMOR_TEXTURE_WIDTH = 64.0F;
  static final float ARMOR_TEXTURE_HEIGHT = 32.0F;
  static final Set<Direction> UPPER_FACES =
      EnumSet.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
  static final Set<Direction> SIDE_FACES =
      EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
  static final Set<Direction> SOLE_FACE = EnumSet.of(Direction.UP);

  private record Half(EquipmentSlot slot, String name, RigArmorSpan span) {}

  private final Map<Half, ModelPart> halves = new HashMap<>();
  private final Map<ModelPart, ModelPart.Cuboid> wholes = new IdentityHashMap<>();
  private final BipedEntityModel<LivingEntity> inner;
  private final BipedEntityModel<LivingEntity> outer;

  RigArmorModels(final ModelPart inner, final ModelPart outer) {
    this.inner = grown(inner);
    this.outer = grown(outer);
  }

  static RigArmorModels load() {
    final EntityModelLoader models = MinecraftClient.getInstance().getEntityModelLoader();
    return new RigArmorModels(
        models.getModelPart(EntityModelLayers.PLAYER_INNER_ARMOR),
        models.getModelPart(EntityModelLayers.PLAYER_OUTER_ARMOR));
  }

  BipedEntityModel<LivingEntity> model(final EquipmentSlot slot) {
    return slot == EquipmentSlot.LEGS ? inner : outer;
  }

  ModelPart part(final EquipmentSlot slot, final String name) {
    final BipedEntityModel<LivingEntity> model = model(slot);
    return switch (name) {
      case "head" -> model.head;
      case "body" -> model.body;
      case "right_arm" -> model.rightArm;
      case "left_arm" -> model.leftArm;
      case "right_leg" -> model.rightLeg;
      case "left_leg" -> model.leftLeg;
      default -> throw new IllegalArgumentException("No armour part named " + name);
    };
  }

  ModelPart.Cuboid whole(final ModelPart part) {
    return wholes.computeIfAbsent(part, whole -> whole.getRandomCuboid(Random.create()));
  }

  ModelPart half(final EquipmentSlot slot, final String name, final RigArmorSpan span) {
    return halves.computeIfAbsent(new Half(slot, name, span), RigArmorModels::cut);
  }

  private static ModelPart cut(final Half half) {
    final EquipmentSlot slot = half.slot();
    final String name = half.name();
    final RigArmorSpan span = half.span();
    final boolean mirror = name.startsWith(LEFT);
    final float dilation = slot == EquipmentSlot.LEGS ? INNER_LEG_DILATION : OUTER_LEG_DILATION;
    return span == RigArmorSpan.UPPER
        ? new ModelPart(
            List.of(cuboid(LEG_V, 0.0F, HALF_LEG, dilation, mirror, UPPER_FACES)), Map.of())
        : new ModelPart(
            List.of(
                cuboid(LEG_V + HALF_LEG, 0.0F, HALF_LEG, dilation, mirror, SIDE_FACES),
                cuboid(LEG_V, -HALF_LEG, 2 * HALF_LEG, dilation, mirror, SOLE_FACE)),
            Map.of());
  }

  private static ModelPart.Cuboid cuboid(
      final int v,
      final float y,
      final float height,
      final float dilation,
      final boolean mirror,
      final Set<Direction> faces) {
    return new ModelPart.Cuboid(
        LEG_U,
        v,
        -LEG_WIDTH / 2.0F,
        y,
        -LEG_WIDTH / 2.0F,
        LEG_WIDTH,
        height,
        LEG_WIDTH,
        dilation,
        dilation,
        dilation,
        mirror,
        ARMOR_TEXTURE_WIDTH,
        ARMOR_TEXTURE_HEIGHT,
        faces);
  }

  private static BipedEntityModel<LivingEntity> grown(final ModelPart root) {
    final BipedEntityModel<LivingEntity> model = new BipedEntityModel<>(root);
    model.child = false;
    return model;
  }
}
