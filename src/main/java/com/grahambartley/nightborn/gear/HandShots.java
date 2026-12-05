package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

public final class HandShots {

  public static final AttachmentType<HandShotMark> TYPE =
      AttachmentRegistry.create(
          Identifier.of(Nightborn.MOD_ID, "hand_shot"),
          builder ->
              builder
                  .persistent(HandShotMark.CODEC)
                  .syncWith(HandShotMark.PACKET_CODEC, AttachmentSyncPredicate.all()));

  private HandShots() {}

  public static void mark(final Entity shot, final int trueBlocks) {
    shot.setAttached(TYPE, HandShotMark.at(shot.getPos(), trueBlocks));
  }

  public static boolean marked(final Entity shot) {
    return shot != null && shot.hasAttached(TYPE);
  }

  public static double gravity(final Entity shot, final double usual) {
    final HandShotMark mark = shot.getAttached(TYPE);
    return mark == null ? usual : mark.gravity(shot.getPos());
  }
}
