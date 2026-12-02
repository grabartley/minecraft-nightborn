package com.grahambartley.nightborn.client.guild;

import com.grahambartley.nightborn.client.wound.DrawScale;
import com.grahambartley.nightborn.client.wound.LimbLayer;
import com.grahambartley.nightborn.client.wound.PieceScale;
import com.grahambartley.nightborn.client.wound.WoundLayer;
import com.grahambartley.nightborn.client.wound.WoundedRigs;
import com.grahambartley.nightborn.dismember.Crawling;
import com.grahambartley.nightborn.guild.HunterLooking;
import com.grahambartley.nightborn.mob.HeadlessBody;
import com.grahambartley.nightborn.render.BustShape;
import com.grahambartley.nightborn.render.HandItemGeoLayer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HunterRenderer<T extends LivingEntity & GeoEntity & HunterLooking>
    extends GeoEntityRenderer<T> implements DrawScale {

  static final float SHADOW_RADIUS = 0.5F;
  static final float VILLAGER_SCALE = 0.9375F;

  public HunterRenderer(final EntityRendererFactory.Context context) {
    super(context, new HunterModel<>());
    this.shadowRadius = SHADOW_RADIUS;
    withScale(VILLAGER_SCALE);
    addRenderLayer(new HandItemGeoLayer<>(this));
    addRenderLayer(new WoundLayer<>(this, this::getAnimatable));
    addRenderLayer(new LimbLayer<>(this, this::getAnimatable, WoundedRigs::silver));
  }

  @Override
  protected float getDeathMaxRotation(final T animatable) {
    return animatable.fallsOnDeath()
            && !Crawling.diesLow(animatable)
            && !HeadlessBody.fallsBeheaded(animatable)
        ? super.getDeathMaxRotation(animatable)
        : 0.0F;
  }

  @Override
  public void renderRecursively(
      final MatrixStack poseStack,
      final T animatable,
      final GeoBone bone,
      final RenderLayer renderType,
      final VertexConsumerProvider bufferSource,
      final VertexConsumer buffer,
      final boolean isReRender,
      final float partialTick,
      final int packedLight,
      final int packedOverlay,
      final int colour) {
    if (!WoundedRigs.draw(animatable, getGeoModel().getModelResource(animatable), bone)
        .descends()) {
      return;
    }
    poseStack.push();
    BustShape.size(poseStack, bone, animatable.bust());
    super.renderRecursively(
        poseStack,
        animatable,
        bone,
        renderType,
        bufferSource,
        buffer,
        isReRender,
        partialTick,
        packedLight,
        packedOverlay,
        colour);
    poseStack.pop();
  }

  @Override
  public void renderCubesOfBone(
      final MatrixStack poseStack,
      final GeoBone bone,
      final VertexConsumer buffer,
      final int packedLight,
      final int packedOverlay,
      final int colour) {
    final Identifier geo = getGeoModel().getModelResource(getAnimatable());
    if (WoundedRigs.drawsCubes(getAnimatable(), geo, bone)
        && !WoundedRigs.drawsLimb(geo, bone, poseStack, buffer, packedLight, packedOverlay)) {
      super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, colour);
    }
  }

  @Override
  public PieceScale drawScale(final Entity entity) {
    return PieceScale.uniform(VILLAGER_SCALE);
  }
}
