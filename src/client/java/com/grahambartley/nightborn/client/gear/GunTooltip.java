package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.client.SyncedServerConfig;
import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunState;
import com.grahambartley.nightborn.gun.Gunfire;
import com.grahambartley.nightborn.gun.PistolItem;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class GunTooltip {

  static final String KEY = "item.nightborn.wheellock_pistol.";

  private GunTooltip() {}

  public static void register() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, type, lines) -> {
          if (stack.getItem() instanceof PistolItem) {
            lines.addAll(1, lines(stack, SyncedServerConfig.get().guns()));
          }
        });
  }

  static List<Text> lines(final ItemStack gun, final GunSettings settings) {
    final GunState state = GunComponents.state(gun);
    return List.of(
        Text.translatable(KEY + "powder", state.powder(), settings.pistolShotsPerPowder())
            .formatted(Formatting.GRAY),
        (state.loaded()
                ? Text.translatable(KEY + "loaded", state.round().getName())
                : Text.translatable(KEY + "unloaded"))
            .formatted(Formatting.GRAY),
        Text.translatable(
                KEY
                    + "fouling."
                    + Gunfire.fouling(gun, settings)
                        .stage(state.fouling())
                        .name()
                        .toLowerCase(Locale.ROOT))
            .formatted(Formatting.DARK_GRAY));
  }
}
