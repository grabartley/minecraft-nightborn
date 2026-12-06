package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.guild.raiding.FormerLeaders;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityType.class)
abstract class EntityTypeMixin {

  @Inject(method = "fromNbt", at = @At("HEAD"))
  private static void nightborn$renameFormerLeader(
      final NbtCompound nbt, final CallbackInfoReturnable<Optional<EntityType<?>>> cir) {
    FormerLeaders.rename(nbt);
  }
}
