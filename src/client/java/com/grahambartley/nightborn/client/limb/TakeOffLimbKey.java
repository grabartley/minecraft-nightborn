package com.grahambartley.nightborn.client.limb;

import com.grahambartley.nightborn.client.DefaultKeys;
import com.grahambartley.nightborn.client.SkillKeys;
import com.grahambartley.nightborn.network.TakeOffLimbPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class TakeOffLimbKey {

  static final String NAME = "key.nightborn.take_off_limb";
  static final int HOLD_TICKS = 30;

  private TakeOffLimbKey() {}

  public static void register() {
    final KeyBinding key =
        KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                NAME, InputUtil.Type.KEYSYM, DefaultKeys.TAKE_OFF_LIMB.code(), SkillKeys.CATEGORY));
    final KeyHold hold = new KeyHold(HOLD_TICKS);
    ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client, key, hold));
  }

  private static void tick(final MinecraftClient client, final KeyBinding key, final KeyHold hold) {
    if (hold.tick(key.isPressed() && client.currentScreen == null)
        && ClientPlayNetworking.canSend(TakeOffLimbPayload.ID)) {
      ClientPlayNetworking.send(TakeOffLimbPayload.INSTANCE);
    }
  }
}
