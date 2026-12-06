package com.grahambartley.nightborn.client.censer;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.censer.CenserSmokeEntity;
import com.grahambartley.nightborn.censer.SmokeCloud;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.Color;

public final class CenserSmokeRenderer extends GeoEntityRenderer<CenserSmokeEntity> {

  static final float MODEL_RADIUS = 1.25F;
  static final float MOST_ALPHA = 0.85F;

  public CenserSmokeRenderer(final EntityRendererFactory.Context context) {
    super(context, new DefaultedEntityGeoModel<>(Identifier.of(Nightborn.MOD_ID, "censer_smoke")));
    this.shadowRadius = 0.0F;
  }

  public static float scale(final float radius) {
    return radius / MODEL_RADIUS;
  }

  public static float alpha(final int age, final int form, final int smoke) {
    return MOST_ALPHA * SmokeCloud.fade(age, form, smoke);
  }

  @Override
  public void render(
      final CenserSmokeEntity cloud,
      final float entityYaw,
      final float partialTick,
      final MatrixStack poseStack,
      final VertexConsumerProvider bufferSource,
      final int packedLight) {
    if (alpha(cloud.age, cloud.formTicks(), cloud.smokeTicks()) <= 0.0F) {
      return;
    }
    poseStack.push();
    final float scale = scale(cloud.radius());
    poseStack.scale(scale, scale, scale);
    super.render(cloud, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    poseStack.pop();
  }

  @Override
  public Color getRenderColor(
      final CenserSmokeEntity cloud, final float partialTick, final int packedLight) {
    return Color.ofRGBA(1.0F, 1.0F, 1.0F, alpha(cloud.age, cloud.formTicks(), cloud.smokeTicks()));
  }

  @Override
  public RenderLayer getRenderType(
      final CenserSmokeEntity cloud,
      final Identifier texture,
      @Nullable final VertexConsumerProvider vertices,
      final float partialTick) {
    return RenderLayer.getEntityTranslucent(texture);
  }
}
