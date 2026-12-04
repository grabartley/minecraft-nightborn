package com.grahambartley.nightborn.servant;

import com.grahambartley.nightborn.speech.Speech;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class OrderCue {

  private OrderCue() {}

  public static void obey(
      final Entity servant,
      final PlayerEntity owner,
      final Identifier lines,
      final Object... args) {
    give(servant, owner, SoundEvents.ENTITY_VILLAGER_YES, 0.7F, lines, args);
  }

  public static void give(
      final Entity servant,
      final PlayerEntity owner,
      final SoundEvent sound,
      final float pitch,
      final Identifier lines,
      final Object... args) {
    servant
        .getWorld()
        .playSound(null, servant.getBlockPos(), sound, SoundCategory.NEUTRAL, 0.8F, pitch);
    Speech.sayOneOf(owner, servant, lines, args);
  }
}
