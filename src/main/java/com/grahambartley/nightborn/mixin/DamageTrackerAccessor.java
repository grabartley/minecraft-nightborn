package com.grahambartley.nightborn.mixin;

import java.util.List;
import net.minecraft.entity.damage.DamageRecord;
import net.minecraft.entity.damage.DamageTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DamageTracker.class)
public interface DamageTrackerAccessor {

  @Accessor("recentDamage")
  List<DamageRecord> nightborn$recentDamage();

  @Accessor("ageOnLastDamage")
  int nightborn$ageOnLastDamage();
}
