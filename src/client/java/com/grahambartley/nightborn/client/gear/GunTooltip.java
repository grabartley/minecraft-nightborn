package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.gun.GunEnchantments;
import com.grahambartley.nightborn.gun.WheellockItem;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class GunTooltip {

  static final String KEY = "item.nightborn.wheellock_pistol.fouling.";

  private GunTooltip() {}

  public static void register() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, type, lines) -> {
          final ClientWorld world = MinecraftClient.getInstance().world;
          if (world != null && stack.getItem() instanceof WheellockItem) {
            GunInfo.of(world, stack)
                .map(gun -> GunEnchantments.applied(stack, gun.stats()))
                .ifPresent(stats -> lines.add(1, fouling(GunContents.of(stack).wear(), stats)));
          }
        });
  }

  static Text fouling(final int wear, final GunStats stats) {
    final int clean = stats.integer(GunStat.CLEAN_SHOTS);
    final int fouled = clean + stats.integer(GunStat.FOULED_SHOTS);
    final String stage = wear <= clean ? "clean" : wear <= fouled ? "fouled" : "choked";
    return Text.translatable(KEY + stage).formatted(Formatting.DARK_GRAY);
  }
}
