package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.network.PlayerCues;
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

  static final String PREFIX = "pistol_";

  private GunCues() {}

  public static String clip(final String action, final boolean rightArm) {
    return PREFIX + action + (rightArm ? "_right" : "_left");
  }

  public static boolean owns(final String clip) {
    return clip.startsWith(PREFIX);
  }

  public static boolean rightArm(final Arm mainArm, final Hand hand) {
    return (hand == Hand.MAIN_HAND) == (mainArm == Arm.RIGHT);
  }

  public static void shown(final LivingEntity holder, final Hand hand, final String action) {
    final boolean right = rightArm(holder.getMainArm(), hand);
    if (holder instanceof ServerPlayerEntity player) {
      PlayerCues.power(player, clip(action, right));
    } else if (holder instanceof Gunhand gunhand) {
      gunhand.showGunwork(action, right);
    }
  }
}
