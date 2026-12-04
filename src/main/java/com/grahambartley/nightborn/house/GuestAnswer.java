package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.look.VampireVoice;
import com.grahambartley.nightborn.speech.Speech;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class GuestAnswer {

  private static final AnswerGap GAP = new AnswerGap();

  private GuestAnswer() {}

  static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> GAP.forget());
  }

  static void speak(
      final ServerPlayerEntity lord, final VampireEntity guest, final Identifier lines) {
    if (!GAP.speaks(guest.getUuid(), lord.getServerWorld().getTime())) {
      return;
    }
    guest.getLookControl().lookAt(lord);
    guest.speak(VampireVoice.TALK);
    Speech.sayOneOf(lord, guest, lines);
  }
}
