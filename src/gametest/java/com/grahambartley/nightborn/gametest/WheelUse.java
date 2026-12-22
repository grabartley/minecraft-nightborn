package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.network.ChooseWheelPayload;
import com.grahambartley.nightborn.wheel.CommandWheel;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

final class WheelUse {

  private WheelUse() {}

  static boolean pick(
      final ServerPlayerEntity player,
      final Entity target,
      final Identifier action,
      final int argument) {
    return CommandWheel.open(player, target)
        && CommandWheel.choose(player, new ChooseWheelPayload(target.getId(), action, argument));
  }

  static boolean forge(
      final ServerPlayerEntity player,
      final Entity target,
      final Identifier action,
      final int argument) {
    return CommandWheel.choose(player, new ChooseWheelPayload(target.getId(), action, argument));
  }

  static ActionResult use(final ServerPlayerEntity player, final Entity target) {
    return UseEntityCallback.EVENT
        .invoker()
        .interact(player, player.getWorld(), Hand.MAIN_HAND, target, null);
  }

  static boolean offers(
      final ServerPlayerEntity player, final Entity target, final Identifier action) {
    return CommandWheel.holder(target)
        .filter(holder -> holder.player() == player)
        .filter(holder -> holder.menu().entries().stream().anyMatch(e -> e.action().equals(action)))
        .isPresent();
  }
}
