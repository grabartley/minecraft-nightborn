package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.trick.CastChainEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class CastChainRenderer extends GeoEntityRenderer<CastChainEntity> {

  static final Identifier RIG = Identifier.of(Nightborn.MOD_ID, "cast_chain");
  static final float LINK_WIDTH = 0.14F;
  static final double SHOULDER = 0.35;
  static final double REACH_OUT = 0.8;
  static final double HAND_DROP = 0.45;
  static final double SNEAK_DROP = 0.1875;
  static final float FIRST_PERSON_X = 0.525F;
  static final float FIRST_PERSON_Y = -0.1F;
  static final double FOV_SCALE = 960.0;

  public CastChainRenderer(final EntityRendererFactory.Context context) {
    super(context, new HookModel());
    this.shadowRadius = 0.0F;
  }

  static Identifier texture(final Identifier weapon) {
    return weapon.withPath(path -> "textures/entity/" + path + ".png");
  }

  static Identifier links(final Identifier weapon) {
    return weapon.withPath(path -> "textures/entity/" + path + "_links.png");
  }

  @Override
  protected void applyRotations(
      final CastChainEntity chain,
      final MatrixStack poseStack,
      final float ageInTicks,
      final float rotationYaw,
      final float partialTick,
      final float nativeScale) {
    super.applyRotations(chain, poseStack, ageInTicks, rotationYaw, partialTick, nativeScale);
    poseStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(chain.getPitch(partialTick)));
  }

  @Override
  public void render(
      final CastChainEntity chain,
      final float entityYaw,
      final float partialTick,
      final MatrixStack poseStack,
      final VertexConsumerProvider bufferSource,
      final int packedLight) {
    super.render(chain, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    if (!(chain.getOwner() instanceof LivingEntity owner) || chain.weapon().isEmpty()) {
      return;
    }
    final Vec3d at = chain.getLerpedPos(partialTick);
    final Vec3d hand = hand(owner, partialTick).subtract(at);
    final Vec3d span = hand.negate();
    if (span.lengthSquared() < 1.0E-4) {
      return;
    }
    final Vec3d direction = span.normalize();
    final Vec3d side = ChainLinks.across(direction);
    final Vec3d up = direction.crossProduct(side).normalize();
    final VertexConsumer consumer =
        bufferSource.getBuffer(
            RenderLayer.getEntityCutoutNoCull(
                links(Registries.ITEM.getId(chain.weapon().getItem()))));
    final MatrixStack.Entry entry = poseStack.peek();
    for (final ChainLinks.Link link : ChainLinks.along(hand, Vec3d.ZERO)) {
      quad(consumer, entry, link.center(), direction, link.turned() ? up : side, packedLight);
    }
  }

  private static void quad(
      final VertexConsumer consumer,
      final MatrixStack.Entry entry,
      final Vec3d center,
      final Vec3d along,
      final Vec3d across,
      final int light) {
    final Vec3d half = along.multiply(ChainLinks.LINK_LENGTH / 2.0);
    final Vec3d wide = across.multiply(LINK_WIDTH / 2.0);
    final Vec3d normal = along.crossProduct(across);
    corner(consumer, entry, center.subtract(half).subtract(wide), 0.0F, 1.0F, normal, light);
    corner(consumer, entry, center.subtract(half).add(wide), 1.0F, 1.0F, normal, light);
    corner(consumer, entry, center.add(half).add(wide), 1.0F, 0.0F, normal, light);
    corner(consumer, entry, center.add(half).subtract(wide), 0.0F, 0.0F, normal, light);
  }

  private static void corner(
      final VertexConsumer consumer,
      final MatrixStack.Entry entry,
      final Vec3d at,
      final float u,
      final float v,
      final Vec3d normal,
      final int light) {
    consumer
        .vertex(entry, (float) at.x, (float) at.y, (float) at.z)
        .color(-1)
        .texture(u, v)
        .overlay(OverlayTexture.DEFAULT_UV)
        .light(light)
        .normal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
  }

  private Vec3d hand(final LivingEntity owner, final float partialTick) {
    final int arm = owner.getMainArm() == Arm.RIGHT ? 1 : -1;
    final MinecraftClient client = MinecraftClient.getInstance();
    if (owner == client.getCameraEntity() && client.options.getPerspective().isFirstPerson()) {
      final double scale = FOV_SCALE / client.options.getFov().getValue();
      return dispatcher
          .camera
          .getProjection()
          .getPosition(arm * FIRST_PERSON_X, FIRST_PERSON_Y)
          .multiply(scale)
          .add(owner.getCameraPosVec(partialTick));
    }
    final float yaw =
        MathHelper.lerp(partialTick, owner.prevBodyYaw, owner.bodyYaw)
            * MathHelper.RADIANS_PER_DEGREE;
    final double sin = MathHelper.sin(yaw);
    final double cos = MathHelper.cos(yaw);
    final double shoulder = arm * SHOULDER;
    final double drop = owner.isInSneakingPose() ? HAND_DROP + SNEAK_DROP : HAND_DROP;
    return owner
        .getCameraPosVec(partialTick)
        .add(-cos * shoulder - sin * REACH_OUT, -drop, -sin * shoulder + cos * REACH_OUT);
  }

  static final class HookModel extends GeoModel<CastChainEntity> {

    @Override
    public Identifier getModelResource(final CastChainEntity chain) {
      return RIG.withPath(path -> "geo/entity/" + path + ".geo.json");
    }

    @Override
    public Identifier getTextureResource(final CastChainEntity chain) {
      return texture(Registries.ITEM.getId(chain.weapon().getItem()));
    }

    @Override
    public Identifier getAnimationResource(final CastChainEntity chain) {
      return RIG.withPath(path -> "animations/entity/" + path + ".animation.json");
    }
  }
}
