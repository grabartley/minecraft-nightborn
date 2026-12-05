package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.client.SkillKeys;
import com.grahambartley.nightborn.network.FireOffHandPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public final class FireOffHandKey {

  static final String NAME = "key.nightborn.fire_off_hand";

  private static KeyBinding key;

  private FireOffHandKey() {}

  public static void register() {
    key =
        KeyBindingHelper.registerKeyBinding(
            new KeyBinding(NAME, InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, SkillKeys.CATEGORY));
    ClientTickEvents.END_CLIENT_TICK.register(FireOffHandKey::tick);
  }

  public static boolean keepsUse(final PlayerEntity player) {
    return key != null
        && keepsUse(key.isPressed(), player.isUsingItem(), player.getActiveHand() == Hand.OFF_HAND);
  }

  static boolean keepsUse(final boolean held, final boolean using, final boolean offHand) {
    return held && using && offHand;
  }

  private static void tick(final MinecraftClient client) {
    while (key.wasPressed()) {
      if (client.currentScreen == null && ClientPlayNetworking.canSend(FireOffHandPayload.ID)) {
        ClientPlayNetworking.send(FireOffHandPayload.INSTANCE);
      }
    }
  }
}
