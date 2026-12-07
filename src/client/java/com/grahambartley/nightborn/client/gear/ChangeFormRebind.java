package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.client.SkillKeys;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

final class ChangeFormRebind {

  private static final InputUtil.Key OLD_DEFAULT =
      InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_R);

  private ChangeFormRebind() {}

  static void register(final KeyBinding changeForm) {
    ClientLifecycleEvents.CLIENT_STARTED.register(
        client -> {
          if (moves(
              KeyBindingHelper.getBoundKeyOf(changeForm),
              KeyBindingHelper.getBoundKeyOf(SkillKeys.power(0)))) {
            changeForm.setBoundKey(changeForm.getDefaultKey());
            KeyBinding.updateKeysByCode();
            client.options.write();
          }
        });
  }

  static boolean moves(final InputUtil.Key changeForm, final InputUtil.Key firstPower) {
    return OLD_DEFAULT.equals(changeForm) && OLD_DEFAULT.equals(firstPower);
  }
}
