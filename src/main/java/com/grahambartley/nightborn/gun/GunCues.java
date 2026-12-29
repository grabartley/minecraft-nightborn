package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.network.PlayerCues;
import java.util.Optional;
import java.util.Set;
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
  static final String CHARGE = "charge";

  private static final Set<String> SHOWN = Set.of(SHOT, MISFIRE, PRIME, SEAT, RAM, CLEAN);

  private GunCues() {}

  public static String clip(final String action, final boolean rightArm) {
    return "pistol_" + action + (rightArm ? "_right" : "_left");
  }

  public static Optional<String> clip(final Arm mainArm, final Hand hand, final String action) {
    final String shown = CHARGE.equals(action) ? PRIME : action;
    return SHOWN.contains(shown)
        ? Optional.of(clip(shown, rightArm(mainArm, hand)))
        : Optional.empty();
  }

  private static boolean rightArm(final Arm mainArm, final Hand hand) {
    return (hand == Hand.MAIN_HAND) == (mainArm == Arm.RIGHT);
  }

  static void shown(final LivingEntity holder, final Hand hand, final String action) {
    if (holder instanceof ServerPlayerEntity player
        && player.getStackInHand(hand).getItem() instanceof WheellockItem) {
      clip(player.getMainArm(), hand, action).ifPresent(clip -> PlayerCues.power(player, clip));
    }
  }
}
