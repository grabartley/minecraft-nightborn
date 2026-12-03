package com.grahambartley.nightborn.sickness;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

final class SicknessHeartbeat {

  static final float VOLUME = 1.0F;
  static final float PITCH = 0.9F;

  private static final AttachmentType<Long> LAST_BEAT =
      AttachmentRegistry.create(Identifier.of(Nightborn.MOD_ID, "old_blood_last_heartbeat"));

  private SicknessHeartbeat() {}

  static void beat(final ServerPlayerEntity player, final int ticksLeft, final int stageTicks) {
    final long now = player.getServerWorld().getTime();
    final Long last = player.getAttached(LAST_BEAT);
    if (last == null
        || HeartbeatPace.due(last, now, HeartbeatPace.interval(ticksLeft, stageTicks))) {
      player.setAttached(LAST_BEAT, now);
      player.playSoundToPlayer(
          SoundEvents.ENTITY_WARDEN_HEARTBEAT, SoundCategory.PLAYERS, VOLUME, PITCH);
    }
  }
}
