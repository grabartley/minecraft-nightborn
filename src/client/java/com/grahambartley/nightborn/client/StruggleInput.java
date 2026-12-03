package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.feeding.BiteGrip;
import com.grahambartley.nightborn.feeding.BiteGrips;
import com.grahambartley.nightborn.network.StrugglePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

final class StruggleInput {

  private static boolean wasDown;

  private StruggleInput() {}

  static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(StruggleInput::tick);
  }

  static boolean pressed(final boolean before, final boolean now) {
    return now && !before;
  }

  private static void tick(final MinecraftClient client) {
    final boolean down = client.options.jumpKey.isPressed();
    if (client.player != null
        && client.currentScreen == null
        && pressed(wasDown, down)
        && BiteGrips.heldBy(client.player).map(BiteGrip::struggles).orElse(false)
        && ClientPlayNetworking.canSend(StrugglePayload.ID)) {
      ClientPlayNetworking.send(StrugglePayload.INSTANCE);
    }
    wasDown = down;
  }
}
