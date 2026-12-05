package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.nightborn.wheel.WheelGate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class GuestAsking {

  private GuestAsking() {}

  public static ActionResult onUse(
      final PlayerEntity player,
      final World world,
      final Hand hand,
      final Entity entity,
      @Nullable final EntityHitResult hit) {
    if (!(player instanceof ServerPlayerEntity lord)
        || !(entity instanceof VampireEntity guest)
        || !asks(
            WheelGate.opensBareHanded(
                hand == Hand.MAIN_HAND,
                lord.getMainHandStack().isEmpty(),
                lord.isSneaking(),
                lord.isSpectator()),
            Vampires.isVampire(lord),
            guest.getTarget() == lord,
            Downed.helpless(guest) || guest.isSleeping())) {
      return ActionResult.PASS;
    }
    GuestSpeech.of(Lordship.judge(lord, guest), GuestSpeech.Offer.NOTHING)
        .ifPresent(lines -> GuestAnswer.speak(lord, guest, lines));
    return ActionResult.SUCCESS;
  }

  public static boolean asks(
      final boolean bareHand, final boolean vampire, final boolean fighting, final boolean unable) {
    return bareHand && vampire && !fighting && !unable;
  }
}
