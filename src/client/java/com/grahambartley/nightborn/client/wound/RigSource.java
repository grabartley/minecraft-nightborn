package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.render.PlayerRigModel;
import com.grahambartley.nightborn.render.PlayerRigRenderer;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public record RigSource(Identifier geo, Identifier texture, PieceScale scale) {

  @SuppressWarnings({"rawtypes", "unchecked"})
  public static Optional<RigSource> of(final LivingEntity entity) {
    if (entity instanceof AbstractClientPlayerEntity player) {
      final SkinTextures skin = player.getSkinTextures();
      return Optional.of(
          new RigSource(
              PlayerRigModel.geo(skin.model() == SkinTextures.Model.SLIM),
              skin.texture(),
              PieceScale.uniform(PlayerRigRenderer.VANILLA_PLAYER_SCALE).times(player.getScale())));
    }
    if (entity instanceof GeoAnimatable animatable
        && MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(entity)
            instanceof GeoEntityRenderer renderer) {
      return Optional.of(
          new RigSource(
              renderer.getGeoModel().getModelResource(animatable),
              renderer.getTextureLocation(animatable),
              (renderer instanceof DrawScale scaled ? scaled.drawScale(entity) : PieceScale.ONE)
                  .times(entity.getScale())));
    }
    return Optional.empty();
  }
}
