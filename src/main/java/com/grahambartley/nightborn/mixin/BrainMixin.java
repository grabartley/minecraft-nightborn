package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.hold.Holds;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Brain.class)
abstract class BrainMixin<E extends LivingEntity> {

  @SuppressWarnings("unchecked")
  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void nightborn$noBrainWhileHeldFromFighting(
      final ServerWorld world, final E entity, final CallbackInfo ci) {
    if (Holds.stopsAttacks(entity)) {
      ((Brain<E>) (Object) this).stopAllTasks(world, entity);
      ci.cancel();
    }
  }
}
