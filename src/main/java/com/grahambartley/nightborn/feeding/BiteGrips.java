package com.grahambartley.nightborn.feeding;

import com.grahambartley.nightborn.Nightborn;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

public final class BiteGrips {

  public static final AttachmentType<BiteGrip> TYPE =
      AttachmentRegistry.create(
          Identifier.of(Nightborn.MOD_ID, "bite_grip"),
          builder -> builder.syncWith(BiteGrip.PACKET_CODEC, AttachmentSyncPredicate.all()));

  private BiteGrips() {}

  public static void register() {}

  public static Optional<BiteGrip> of(final Entity victim) {
    return Optional.ofNullable(victim.getAttached(TYPE));
  }

  public static Optional<BiteGrip> heldBy(final Entity victim) {
    return of(victim).filter(grip -> victim.getWorld().getEntityById(grip.biter()) != null);
  }

  static void show(final Entity victim, final BiteGrip grip) {
    if (!grip.equals(victim.getAttached(TYPE))) {
      victim.setAttached(TYPE, grip);
    }
  }

  static void clear(final Entity victim) {
    if (victim.hasAttached(TYPE)) {
      victim.removeAttached(TYPE);
    }
  }
}
