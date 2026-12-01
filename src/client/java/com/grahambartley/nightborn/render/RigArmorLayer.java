package com.grahambartley.nightborn.render;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.trim.ArmorTrim;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animation.AnimationProcessor;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.Color;

public final class RigArmorLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

  static final int UNDYED = -6265536;

  enum Hang {
    WHOLE,
    BELOW,
    CUFF
  }

  record Piece(EquipmentSlot slot, String part, Hang hang) {

    Piece(final EquipmentSlot slot, final String part) {
      this(slot, part, Hang.WHOLE);
    }

    boolean belowTheJoint() {
      return hang == Hang.BELOW;
    }

    boolean worn(final ArmorDraw draw, final RigArmorSpan span) {
      if (hang == Hang.CUFF) {
        return draw == ArmorDraw.GECKO && span.split();
      }
      return draw != ArmorDraw.NONE;
    }
  }

  static final Map<String, List<Piece>> PIECES =
      Map.ofEntries(
          Map.entry("armor_head", List.of(new Piece(EquipmentSlot.HEAD, "head"))),
          Map.entry("armor_body", List.of(new Piece(EquipmentSlot.CHEST, "body"))),
          Map.entry("armor_right_arm", List.of(new Piece(EquipmentSlot.CHEST, "right_arm"))),
          Map.entry("armor_left_arm", List.of(new Piece(EquipmentSlot.CHEST, "left_arm"))),
          Map.entry(
              "armor_right_leg",
              List.of(
                  new Piece(EquipmentSlot.LEGS, "right_leg"),
                  new Piece(EquipmentSlot.FEET, "right_leg", Hang.CUFF))),
          Map.entry(
              "armor_left_leg",
              List.of(
                  new Piece(EquipmentSlot.LEGS, "left_leg"),
                  new Piece(EquipmentSlot.FEET, "left_leg", Hang.CUFF))),
          Map.entry(
              "armor_right_shin", List.of(new Piece(EquipmentSlot.LEGS, "right_leg", Hang.BELOW))),
          Map.entry(
              "armor_left_shin", List.of(new Piece(EquipmentSlot.LEGS, "left_leg", Hang.BELOW))),
          Map.entry(
              "armor_right_boot", List.of(new Piece(EquipmentSlot.FEET, "right_leg", Hang.BELOW))),
          Map.entry(
              "armor_left_boot", List.of(new Piece(EquipmentSlot.FEET, "left_leg", Hang.BELOW))));

  private final Supplier<LivingEntity> wearer;
  private RigArmorModels models;

  public RigArmorLayer(final GeoRenderer<T> renderer, final Supplier<LivingEntity> wearer) {
    super(renderer);
    this.wearer = wearer;
  }

  public static boolean anchor(final String bone) {
    return PIECES.containsKey(bone);
  }

  public static void hideAnchors(final AnimationProcessor<?> bones) {
    PIECES
        .keySet()
        .forEach(
            name -> {
              final GeoBone anchor = bones.getBone(name);
              if (anchor != null) {
                anchor.setHidden(true);
              }
            });
  }

  @Override
  public void renderForBone(
      final MatrixStack poseStack,
      final T animatable,
      final GeoBone bone,
      final RenderLayer renderType,
      final VertexConsumerProvider bufferSource,
      final VertexConsumer buffer,
      final float partialTick,
      final int packedLight,
      final int packedOverlay) {
    final LivingEntity wearing = wearer.get();
    if (wearing == null) {
      return;
    }
    for (final Piece piece : PIECES.getOrDefault(bone.getName(), List.of())) {
      wear(poseStack, bone, piece, wearing, bufferSource, partialTick, packedLight, packedOverlay);
    }
  }

  private void wear(
      final MatrixStack poseStack,
      final GeoBone bone,
      final Piece piece,
      final LivingEntity wearing,
      final VertexConsumerProvider bufferSource,
      final float partialTick,
      final int packedLight,
      final int packedOverlay) {
    final ItemStack stack = wearing.getEquippedStack(piece.slot());
    final ArmorDraw draw = ArmorDraw.of(stack.getItem());
    if (draw == ArmorDraw.NONE) {
      return;
    }
    if (models == null) {
      models = RigArmorModels.load();
    }
    final BipedEntityModel<LivingEntity> model = models.model(piece.slot());
    final ModelPart whole = models.part(piece.slot(), piece.part());
    if (whole.isEmpty() || bone.getCubes().isEmpty()) {
      return;
    }
    final ModelPart.Cuboid full = models.whole(whole);
    final RigArmorSpan span =
        RigArmorSpan.of(
            piece.belowTheJoint(),
            bone.getCubes().getFirst().size().y,
            Math.abs(full.maxY - full.minY));
    if (!piece.worn(draw, span)) {
      return;
    }
    final boolean gecko = draw == ArmorDraw.GECKO;
    final ModelPart part =
        gecko || !span.split() ? whole : models.half(piece.slot(), piece.part(), span);
    poseStack.push();
    poseStack.scale(-1.0F, -1.0F, 1.0F);
    fit(poseStack, bone, part, full, span, gecko);
    if (gecko
        && GeoRenderProvider.of(stack).getGeoArmorRenderer(wearing, stack, piece.slot(), model)
            instanceof GeoArmorRenderer<?> geo) {
      geo.prepForRender(wearing, stack, piece.slot(), model, bufferSource, partialTick, 0, 0, 0, 0);
      geo.applyBoneVisibilityByPart(piece.slot(), part, model);
      if (geo instanceof ClothingRenderer<?> clothing) {
        clothing.wear(span);
      }
      geo.render(poseStack, null, packedLight, packedOverlay, Color.WHITE.argbInt());
    } else if (stack.getItem() instanceof ArmorItem armor) {
      render(
          poseStack,
          bufferSource,
          stack,
          armor.getMaterial(),
          piece.slot(),
          part,
          packedLight,
          packedOverlay);
    }
    poseStack.pop();
  }

  private void render(
      final MatrixStack poseStack,
      final VertexConsumerProvider bufferSource,
      final ItemStack stack,
      final RegistryEntry<ArmorMaterial> material,
      final EquipmentSlot slot,
      final ModelPart part,
      final int light,
      final int overlay) {
    final boolean legs = slot == EquipmentSlot.LEGS;
    final int color =
        stack.isIn(ItemTags.DYEABLE) ? DyedColorComponent.getColor(stack, UNDYED) : -1;
    for (final ArmorMaterial.Layer layer : material.value().layers()) {
      part.render(
          poseStack,
          bufferSource.getBuffer(RenderLayer.getArmorCutoutNoCull(layer.getTexture(legs))),
          light,
          overlay,
          layer.isDyeable() ? color : -1);
    }
    final ArmorTrim trim = stack.get(DataComponentTypes.TRIM);
    if (trim != null) {
      final Sprite sprite =
          MinecraftClient.getInstance()
              .getBakedModelManager()
              .getAtlas(TexturedRenderLayers.ARMOR_TRIMS_ATLAS_TEXTURE)
              .getSprite(
                  legs ? trim.getLeggingsModelId(material) : trim.getGenericModelId(material));
      part.render(
          poseStack,
          sprite.getTextureSpecificVertexConsumer(
              bufferSource.getBuffer(
                  TexturedRenderLayers.getArmorTrims(trim.getPattern().value().decal()))),
          light,
          overlay);
    }
    if (stack.hasGlint()) {
      part.render(
          poseStack, bufferSource.getBuffer(RenderLayer.getArmorEntityGlint()), light, overlay);
    }
  }

  private static void fit(
      final MatrixStack poseStack,
      final GeoBone bone,
      final ModelPart part,
      final ModelPart.Cuboid full,
      final RigArmorSpan span,
      final boolean wholePiece) {
    final GeoCube cube = bone.getCubes().getFirst();
    final float fullHeight = Math.abs(full.maxY - full.minY);
    final float scaleX = (float) (cube.size().x / Math.abs(full.maxX - full.minX));
    final float scaleY = span.split() ? 1.0F : (float) (cube.size().y / fullHeight);
    final float scaleZ = (float) (cube.size().z / Math.abs(full.maxZ - full.minZ));
    final float top =
        wholePiece && span == RigArmorSpan.LOWER
            ? bone.getPivotY() + fullHeight - (float) cube.size().y
            : bone.getPivotY();
    part.setPivot(
        -(bone.getPivotX() - ((bone.getPivotX() * scaleX) - bone.getPivotX()) / scaleX),
        -(top - ((top * scaleY) - top) / scaleY),
        bone.getPivotZ() - ((bone.getPivotZ() * scaleZ) - bone.getPivotZ()) / scaleZ);
    part.pitch = -bone.getRotX();
    part.yaw = -bone.getRotY();
    part.roll = bone.getRotZ();
    poseStack.scale(scaleX, scaleY, scaleZ);
  }
}
