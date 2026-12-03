package com.grahambartley.nightborn.render;

import com.grahambartley.nightborn.batform.BatHang;
import com.grahambartley.nightborn.mob.LevitationGait;
import com.grahambartley.nightborn.mob.NightbornMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoReplacedEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class BatFormAnimatable implements GeoReplacedEntity {

  public static final BatFormAnimatable INSTANCE = new BatFormAnimatable();

  static final int BLEND_TICKS = 3;
  static final RawAnimation LEAN = RawAnimation.begin().thenLoop(BatLean.CLIP);

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  private BatFormAnimatable() {}

  @Override
  public EntityType<?> getReplacingEntityType() {
    return NightbornMobs.VAMPIRE_BAT;
  }

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    controllers.add(flight(this), lean(this));
  }

  static <T extends GeoAnimatable> AnimationController<T> flight(final T animatable) {
    return new AnimationController<>(
        animatable,
        "flight",
        BLEND_TICKS,
        state -> {
          final BatFormPose pose =
              pose(state.getData(DataTickets.ENTITY), state.getLimbSwingAmount());
          final AnimationController<T> controller = state.getController();
          if (controller.getAnimationSpeed() != pose.clipSpeed()) {
            controller.setAnimationSpeed(pose.clipSpeed());
            controller.forceAnimationReset();
          }
          return state.setAndContinue(
              BatFormClip.next(pose, BatFormClip.playing(controller.getCurrentRawAnimation()))
                  .clip());
        });
  }

  static <T extends GeoAnimatable> AnimationController<T> lean(final T animatable) {
    final BatLean lean = new BatLean();
    return new AnimationController<>(
        animatable,
        "lean",
        BLEND_TICKS,
        state -> {
          final Entity entity = state.getData(DataTickets.ENTITY);
          if (BatHang.isHanging(entity)) {
            return PlayState.STOP;
          }
          final double amount =
              lean.observe(
                  entity.age, !entity.isOnGround(), LevitationGait.horizontalSpeed(entity));
          MathParser.setVariable(BatLean.VARIABLE, () -> amount);
          return state.setAndContinue(LEAN);
        });
  }

  private static BatFormPose pose(final Entity entity, final float limbSwingAmount) {
    return BatFormPose.of(
        BatHang.isHanging(entity), entity.isOnGround(), limbSwingAmount, entity.isSprinting());
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
