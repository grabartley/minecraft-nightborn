package com.grahambartley.nightborn.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

  @Accessor("lastDamageTime")
  long nightborn$lastDamageTime();
}
