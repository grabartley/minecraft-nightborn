package com.grahambartley.nightborn.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

  @Accessor("lastDamageTime")
  long nightborn$lastDamageTime();

  @Invoker("getHandSwingDuration")
  int nightborn$handSwingDuration();
}
