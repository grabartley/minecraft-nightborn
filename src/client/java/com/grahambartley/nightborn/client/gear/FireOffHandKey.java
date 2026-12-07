package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.client.DefaultKeys;
import com.grahambartley.nightborn.client.SkillKeys;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public final class FireOffHandKey {

  static final String NAME = "key.nightborn.fire_off_hand";

  private static KeyBinding key;

  private FireOffHandKey() {}

  public static void register() {
    key =
        KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                NAME, InputUtil.Type.KEYSYM, DefaultKeys.FIRE_OFF_HAND.code(), SkillKeys.CATEGORY));
    ClientTickEvents.END_CLIENT_TICK.register(FireOffHandKey::tick);
  }

  public static boolean keepsUse(final PlayerEntity player) {
    return key != null
        && keepsUse(key.isPressed(), player.isUsingItem(), player.getActiveHand() == Hand.OFF_HAND);
  }

  static boolean keepsUse(final boolean held, final boolean using, final boolean offHand) {
    return held && using && offHand;
  }

  static boolean fires(
      final boolean ranged, final boolean busy, final boolean breaking, final boolean spectating) {
    return ranged && !busy && !breaking && !spectating;
  }

  private static void tick(final MinecraftClient client) {
    while (key.wasPressed()) {
      final ClientPlayerEntity player = client.player;
      if (client.currentScreen == null
          && player != null
          && client.interactionManager != null
          && fires(
              player.getOffHandStack().getItem() instanceof RangedWeaponItem,
              player.isUsingItem(),
              client.interactionManager.isBreakingBlock(),
              player.isSpectator())) {
        final ActionResult result = client.interactionManager.interactItem(player, Hand.OFF_HAND);
        if (result.shouldSwingHand()) {
          player.swingHand(Hand.OFF_HAND);
        }
        if (result.isAccepted()) {
          client.gameRenderer.firstPersonRenderer.resetEquipProgress(Hand.OFF_HAND);
        }
      }
    }
  }
}
