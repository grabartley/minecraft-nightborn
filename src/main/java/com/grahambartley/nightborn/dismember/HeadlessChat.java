package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.server.ServerConfigService;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.message.ChatVisibility;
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
    sender.getServer().sendMessage(Text.translatable(CHAT, sender.getDisplayName(), content));
    final int range = ServerConfigService.current().dismemberment().headlessVoiceRange();
    for (final ServerPlayerEntity listener : sender.getServerWorld().getPlayers()) {
      if (listener.getClientChatVisibility() == ChatVisibility.FULL
          && HeadlessRules.hears(listener.squaredDistanceTo(sender), range, false, false)) {
        listener.sendMessage(line, false);
      }
    }
  }
}
