package com.grahambartley.nightborn.dismember;

import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class HeadlessChat {

  static final String CHAT = "chat.type.text";

  private HeadlessChat() {}

  static void register() {
    ServerMessageEvents.ALLOW_CHAT_MESSAGE.register(
        (message, sender, params) -> {
          if (!Headless.on(sender)) {
            return true;
          }
          muffle(sender, message.getSignedContent());
          return false;
        });
  }

  private static void muffle(final ServerPlayerEntity sender, final String content) {
    final Text line = Text.translatable(CHAT, sender.getDisplayName(), ChatMuffle.of(content));
    for (final ServerPlayerEntity listener : sender.getServerWorld().getPlayers()) {
      if (HeadlessRules.overhears(listener.squaredDistanceTo(sender))) {
        listener.sendMessage(line, false);
      }
    }
  }
}
