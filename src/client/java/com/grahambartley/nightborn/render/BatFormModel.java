package com.grahambartley.nightborn.render;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.movement.SpeedSmoother;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public final class BatFormModel extends DefaultedEntityGeoModel<BatFormAnimatable> {

  static final DataTicket<BatLean> LEAN = new DataTicket<>("nightborn_bat_lean", BatLean.class);

  public BatFormModel() {
    super(Identifier.of(Nightborn.MOD_ID, "vampire_bat"), true);
  }

  @Override
  public void applyMolangQueries(
      final AnimationState<BatFormAnimatable> animationState, final double animTime) {
    final Entity entity = animationState.getData(DataTickets.ENTITY);
    if (entity == null) {
      return;
    }
    final AnimatableInstanceCache cache =
        animationState.getAnimatable().getAnimatableInstanceCache();
    BatLean lean = cache.getDataPoint(entity.getId(), LEAN);
    if (lean == null) {
      lean = new BatLean();
      cache.addDataPoint(entity.getId(), LEAN, lean);
    }
    final double amount =
        lean.observe(entity.age, !entity.isOnGround(), SpeedSmoother.horizontalSpeed(entity));
    MathParser.setVariable(BatLean.VARIABLE, () -> amount);
  }
}
