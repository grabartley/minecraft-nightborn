package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.Nightborn;
import java.util.Optional;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;

public final class SilverLimbModel {

  static final Identifier GEO = Identifier.of(Nightborn.MOD_ID, "geo/entity/silver_limb.geo.json");
  static final Identifier TEXTURE =
      Identifier.of(Nightborn.MOD_ID, "textures/entity/silver_limb.png");
  static final float PIXEL = 16.0F;

  private SilverLimbModel() {}

  public static RenderLayer layer() {
    return RenderLayer.getEntityCutoutNoCull(TEXTURE);
  }

  public static Optional<GeoBone> bone(final String name) {
    final BakedGeoModel model = GeckoLibCache.getBakedModels().get(GEO);
    return model == null ? Optional.empty() : model.getBone(name);
  }

  public static void drawAt(
      final MatrixStack stack,
      final GeoBone rigBone,
      final GeoBone silver,
      final VertexConsumer buffer,
      final int light,
      final int overlay) {
    stack.push();
    stack.translate(
        (rigBone.getPivotX() - silver.getPivotX()) / PIXEL,
        (rigBone.getPivotY() - silver.getPivotY()) / PIXEL,
        (rigBone.getPivotZ() - silver.getPivotZ()) / PIXEL);
    GeoCubes.draw(stack, silver, buffer, light, overlay, -1);
    stack.pop();
  }

  public static void draw(
      final MatrixStack stack,
      final GeoBone silver,
      final VertexConsumer buffer,
      final int light,
      final int overlay) {
    GeoCubes.draw(stack, silver, buffer, light, overlay, -1);
  }
}
