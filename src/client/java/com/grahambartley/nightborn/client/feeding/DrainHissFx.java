package com.grahambartley.nightborn.client.feeding;

import com.grahambartley.nightborn.client.PlayerSkin;
import com.grahambartley.nightborn.feeding.DrainHiss;
import com.grahambartley.nightborn.sound.NightbornSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;

public final class DrainHissFx {

  private DrainHissFx() {}

  public static void hiss(final PlayerEntity player) {
    player
        .getWorld()
        .playSound(
            player.getX(),
            player.getY(),
            player.getZ(),
            DrainHiss.of(PlayerSkin.slim(player)),
            SoundCategory.PLAYERS,
            1.0F,
            NightbornSounds.variedPitch(player.getRandom()),
            false);
  }
}
