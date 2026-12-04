package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.look.VampireVoice;
import com.grahambartley.nightborn.speech.Speech;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class GuestAsking {

  private static final AnswerGap GAP = new AnswerGap();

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
            hand == Hand.MAIN_HAND,
            lord.getMainHandStack().isEmpty(),
            lord.isSneaking(),
            lord.isSpectator(),
            Vampires.isVampire(lord),
            guest.getTarget() == lord,
            Downed.helpless(guest) || guest.isSleeping())) {
      return ActionResult.PASS;
    }
    GuestSpeech.of(Lordship.judge(lord, guest), GuestSpeech.Offer.NOTHING)
        .ifPresent(lines -> answer(lord, guest, lines));
    return ActionResult.SUCCESS;
  }

  public static boolean asks(
      final boolean mainHand,
      final boolean emptyHand,
      final boolean sneaking,
      final boolean spectator,
      final boolean vampire,
      final boolean fighting,
      final boolean unable) {
    return mainHand && emptyHand && !sneaking && !spectator && vampire && !fighting && !unable;
  }

  static void answer(
      final ServerPlayerEntity lord, final VampireEntity guest, final Identifier lines) {
    if (!GAP.speaks(guest.getUuid(), lord.getServerWorld().getTime())) {
      return;
    }
    guest.getLookControl().lookAt(lord);
    guest.speak(VampireVoice.TALK);
    Speech.sayOneOf(lord, guest, lines);
  }
}
