package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.network.PlayerCues;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

public final class GunCues {

  public static final String AIM = "aim";
  public static final String SHOT = "shot";
  public static final String MISFIRE = "misfire";
  public static final String PRIME = "prime";
  public static final String SEAT = "seat";
  public static final String RAM = "ram";
  public static final String CLEAN = "clean";

  private GunCues() {}

  public static String clip(final String clips, final String action, final boolean rightArm) {
    return clips + "_" + action + (rightArm ? "_right" : "_left");
  }

  public static boolean rightArm(final Arm mainArm, final Hand hand) {
    return (hand == Hand.MAIN_HAND) == (mainArm == Arm.RIGHT);
  }

  public static void shown(final LivingEntity holder, final Hand hand, final String action) {
    final boolean right = rightArm(holder.getMainArm(), hand);
    final Optional<GunProfile> profile = GunItem.profile(holder.getStackInHand(hand));
    if (profile.isEmpty()) {
      return;
    }
    final String clip = clip(profile.get().clips(), action, right);
    if (holder instanceof ServerPlayerEntity player) {
      PlayerCues.power(player, clip);
    } else if (holder instanceof Gunhand gunhand) {
      gunhand.showGunwork(clip, action);
    }
  }
}
