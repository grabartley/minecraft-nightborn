package com.grahambartley.nightborn.client.anim;

import com.grahambartley.nightborn.client.HeldGrips;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

public final class HeldKicks {

  private HeldKicks() {}

  public static void register() {
    ClientTickEvents.END_WORLD_TICK.register(
        world -> {
          if (MinecraftClient.getInstance().isPaused()) {
            return;
          }
          HeldGrips.held()
              .forEach(
                  held ->
                      held.victim()
                          .limbAnimator
                          .updateLimbs(
                              HeldThrash.speed(held.grip().struggles(), held.grip().share()),
                              HeldThrash.MULTIPLIER));
        });
  }
}
