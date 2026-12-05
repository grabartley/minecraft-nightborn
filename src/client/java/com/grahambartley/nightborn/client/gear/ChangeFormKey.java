package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.client.SkillKeys;
import com.grahambartley.nightborn.network.ChangeFormPayload;
import com.grahambartley.nightborn.trick.TrickKeys;
import com.grahambartley.nightborn.trick.TrickWeaponItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class ChangeFormKey {

  private static KeyBinding key;

  private ChangeFormKey() {}

  public static void register() {
    key =
        KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                TrickKeys.CHANGE_FORM, InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, SkillKeys.CATEGORY));
    ClientTickEvents.END_CLIENT_TICK.register(ChangeFormKey::tick);
  }

  static boolean sends(
      final boolean trickInHand, final boolean screenOpen, final boolean spectating) {
    return trickInHand && !screenOpen && !spectating;
  }

  private static void tick(final MinecraftClient client) {
    while (key.wasPressed()) {
      if (client.player != null
          && sends(
              client.player.getMainHandStack().getItem() instanceof TrickWeaponItem,
              client.currentScreen != null,
              client.player.isSpectator())
          && ClientPlayNetworking.canSend(ChangeFormPayload.ID)) {
        ClientPlayNetworking.send(ChangeFormPayload.INSTANCE);
      }
    }
  }
}
